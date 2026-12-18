package com.arturoller.ghproxy.exception;

import org.springframework.http.HttpStatus;

public class RepositoryAlreadySavedException extends GithubProxyException {
    public RepositoryAlreadySavedException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
