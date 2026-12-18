package com.arturoller.ghproxy.exception;

import com.arturoller.ghproxy.dto.ErrorMessageDto;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GithubProxyExceptionHandler {
    @ExceptionHandler(GithubProxyException.class)
    public ResponseEntity<ErrorMessageDto> handleGhProxy(GithubProxyException e) {
        log.info("{} -> {}: {}", e.getClass().getSimpleName(), e.getStatus(), e.getMessage());
        return error(e.getStatus(), e.getMessage());
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<ErrorMessageDto> handleGithubNotFound(FeignException.NotFound e) {
        return error(HttpStatus.NOT_FOUND, "Repository not found on GitHub");
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ErrorMessageDto> handleGithubError(FeignException e) {
        log.warn("GitHub API error: {}", e.status());
        return error(HttpStatus.BAD_GATEWAY, "GitHub API error");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorMessageDto> handleDataIntegrity(DataIntegrityViolationException e) {
        return error(HttpStatus.CONFLICT, "Repository already saved");
    }

    private static ResponseEntity<ErrorMessageDto> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorMessageDto(message, status));
    }
}
