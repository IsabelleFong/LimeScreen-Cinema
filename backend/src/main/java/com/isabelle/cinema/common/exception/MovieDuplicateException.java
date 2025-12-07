package com.isabelle.cinema.common.exception;

public class MovieDuplicateException extends RuntimeException {
    public MovieDuplicateException(String message) {
        super(message);
    }
}
