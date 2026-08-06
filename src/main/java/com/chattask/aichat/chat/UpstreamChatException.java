package com.chattask.aichat.chat;

public class UpstreamChatException extends RuntimeException {
    private final int status;

    public UpstreamChatException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
