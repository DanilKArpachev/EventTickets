package org.example.exception;

/** Место успел занять другой покупатель, либо время брони вышло. */
public class SeatAlreadyTakenException extends ValidationException {
    public SeatAlreadyTakenException(String message) { super(message); }
}
