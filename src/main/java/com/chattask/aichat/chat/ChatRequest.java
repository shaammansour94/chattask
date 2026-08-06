package com.chattask.aichat.chat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ChatRequest(
        @NotBlank
        @Size(max = 12000)
        String prompt,

        @Valid
        @Size(max = 40)
        List<ChatMessage> history
) {
}
