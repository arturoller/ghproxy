package com.arturoller.ghproxy.exception;

import org.springframework.http.HttpStatus;

public abstract class GhProxyException extends RuntimeException {
    private final HttpStatus status;

    public GhProxyException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
