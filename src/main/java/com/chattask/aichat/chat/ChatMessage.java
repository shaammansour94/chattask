package com.chattask.aichat.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChatMessage(
        @NotBlank
        @Pattern(regexp = "system|user|assistant", message = "role must be system, user, or assistant")
        String role,

        @NotBlank
        @Size(max = 12000)
        String content
) {
}
