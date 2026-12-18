package com.arturoller.ghproxy.config;

import feign.RetryableException;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
public class GithubFeignConfig {
    private static final Set<Integer> RETRYABLE_STATUSE = Set.of(502, 503, 504);

    @Bean
    Retryer retryer() {
        return new Retryer.Default(200, 2000, 3);
    }

    @Bean
    ErrorDecoder errorDecoder() {
        ErrorDecoder decoder = new ErrorDecoder.Default();
        return (method, response) -> {
            Exception exception = decoder.decode(method, response);
            if (exception instanceof RetryableException) {
                return exception;
            }
            if (RETRYABLE_STATUSE.contains(response.status())) {
                log.warn("{} returned status {}, retrying", method, response.status());
                return new RetryableException(
                        response.status(),
                        exception.getMessage(),
                        response.request().httpMethod(),
                        exception,
                        (Long) null,
                        response.request()
                );
            }
            return exception;
        };
    }
}
