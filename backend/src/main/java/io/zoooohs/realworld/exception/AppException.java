package io.zoooohs.realworld.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AppException extends RuntimeException {
    private final HttpStatus status;
    private final Error error;

    public AppException(HttpStatus status, String message, String... args) {
        this.status = status;
        this.error = new Error(message, args);
    }
}
