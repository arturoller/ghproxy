package com.arturoller.ghproxy.exception;

import org.springframework.http.HttpStatus;

public class RepositoryNotFoundException extends GhProxyException {
    public RepositoryNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}
