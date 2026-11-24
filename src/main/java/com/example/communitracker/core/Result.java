package com.example.communitracker.core;

@SuppressWarnings("java:S2326")
public sealed interface Result<T> {
    record Success<T>(T data) implements Result<T> {}

    /** Falha previsível. {@code kind} permite ao adaptador de entrada escolher o status sem exceções. */
    record Failure<T>(String errorMessage, Kind kind) implements Result<T> {
        public Failure(String errorMessage) {
            this(errorMessage, Kind.DEFAULT);
        }
    }

    enum Kind { DEFAULT, FORBIDDEN }
}
