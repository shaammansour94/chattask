package com.chattask.aichat.chat;

import java.util.List;

public record OpenAiResponse(List<Choice> choices) {
    public String firstMessageContent() {
        if (choices == null || choices.isEmpty() || choices.getFirst().message() == null) {
            return null;
        }
        return choices.getFirst().message().content();
    }

    public record Choice(ChatMessage message) {
    }
}
