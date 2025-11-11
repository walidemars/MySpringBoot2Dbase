package ru.nikitinsky.MySpringBoot2Dbase.exception;

public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
