package com.chattask.aichat.chat;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ChatService {
    private static final String SYSTEM_PROMPT = "You are a helpful, concise assistant.";

    private final ChatProperties properties;
    private final WebClient webClient;

    public ChatService(ChatProperties properties, WebClient.Builder builder) {
        this.properties = properties;
        this.webClient = builder
                .baseUrl(trimTrailingSlash(properties.baseUrl()))
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public ChatResponse reply(ChatRequest request) {
        if (properties.mockEnabled()) {
            return new ChatResponse("Mock response: " + request.prompt(), "mock");
        }

        if (properties.apiKey() == null || properties.apiKey().isBlank()) {
            throw new UpstreamChatException(503, "OPENAI_API_KEY is not configured.");
        }

        var payload = Map.of(
                "model", properties.model(),
                "messages", messagesFor(request)
        );

        try {
            var response = webClient.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.apiKey())
                    .bodyValue(payload)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                            clientResponse -> clientResponse.bodyToMono(OpenAiErrorResponse.class)
                                    .defaultIfEmpty(new OpenAiErrorResponse(null))
                                    .flatMap(body -> Mono.error(new UpstreamChatException(
                                            clientResponse.statusCode().value(),
                                            errorMessage(body, clientResponse.statusCode().value())
                                    ))))
                    .bodyToMono(OpenAiResponse.class)
                    .timeout(Duration.ofSeconds(properties.timeoutSeconds()))
                    .block();

            var content = response == null ? null : response.firstMessageContent();
            if (content == null || content.isBlank()) {
                throw new UpstreamChatException(502, "The model returned an empty response.");
            }
            return new ChatResponse(content, properties.model());
        } catch (WebClientResponseException exception) {
            throw new UpstreamChatException(exception.getStatusCode().value(), "Chat provider rejected the request.");
        } catch (UpstreamChatException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new UpstreamChatException(504, "The chat provider did not respond in time.");
        }
    }

    private List<ChatMessage> messagesFor(ChatRequest request) {
        var messages = new ArrayList<ChatMessage>();
        messages.add(new ChatMessage("system", SYSTEM_PROMPT));
        if (request.history() != null) {
            messages.addAll(request.history());
        }
        messages.add(new ChatMessage("user", request.prompt()));
        return messages;
    }

    private static String trimTrailingSlash(String value) {
        if (value == null || value.isBlank()) {
            return "https://api.openai.com/v1";
        }
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    private static String errorMessage(OpenAiErrorResponse response, int status) {
        if (response != null && response.error() != null && response.error().message() != null) {
            return response.error().message();
        }
        return "Chat provider returned HTTP " + status + ".";
    }
}
