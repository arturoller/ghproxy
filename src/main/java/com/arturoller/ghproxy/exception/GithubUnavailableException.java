package com.arturoller.ghproxy.exception;

import org.springframework.http.HttpStatus;

public class GithubUnavailableException extends GithubProxyException {
    public GithubUnavailableException(String message, Throwable cause) {
        super(message, HttpStatus.SERVICE_UNAVAILABLE, cause);
    }
}
