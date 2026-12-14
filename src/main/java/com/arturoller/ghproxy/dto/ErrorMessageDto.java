package com.arturoller.ghproxy.dto;

import org.springframework.http.HttpStatus;

public record ErrorMessageDto(
        String message,
        HttpStatus status
) {
}
