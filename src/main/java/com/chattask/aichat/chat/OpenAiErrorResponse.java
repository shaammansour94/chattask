package com.chattask.aichat.chat;

public record OpenAiErrorResponse(ErrorDetail error) {
    public record ErrorDetail(String message, String type, String code) {
    }
}
