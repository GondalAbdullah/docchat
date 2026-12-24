package com.learn.docchat.common;

import com.google.genai.errors.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** One place that turns exceptions into clean JSON errors. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler
    public ProblemDetail handle(ApiException e) {
        log.warn("Gemini error {}: {}", e.code(), e.message());
        return e.code() == 429
                ? ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS, "Free AI limit reached. Wait a minute and try again.")
                : ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "The AI service failed. Try again.");
    }

    @ExceptionHandler
    public ProblemDetail handle(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }
}
