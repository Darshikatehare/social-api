package com.social.api.exception;

public class GuardrailException extends RuntimeException {
    private final String reason;

    public GuardrailException(String message, String reason) {
        super(message);
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}
