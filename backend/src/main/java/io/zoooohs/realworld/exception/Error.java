package io.zoooohs.realworld.exception;

import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
public class Error {
    private final Map<String, List<String>> errors;

    public Error(String message, String... args) {
        this.errors = Map.of(message, List.of(args));
    }

    public Error(Map<String, List<String>> errors) {
        this.errors = errors;
    }
}
