package com.chattask.aichat.chat;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "chat.openai")
public record ChatProperties(
        String apiKey,
        String baseUrl,
        String model,
        int timeoutSeconds,
        boolean mockEnabled
) {
}
