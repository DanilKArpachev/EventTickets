package org.example.exception;

/** Нарушено бизнес-правило. Текст показывается пользователю. */
public class ValidationException extends Exception {
    public ValidationException(String message) { super(message); }
}
