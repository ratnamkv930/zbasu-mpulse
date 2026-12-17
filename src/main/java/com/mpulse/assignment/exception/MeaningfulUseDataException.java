package com.mpulse.assignment.exception;

public class MeaningfulUseDataException extends RuntimeException {

    public MeaningfulUseDataException(String message) {
        super(message);
    }

    public MeaningfulUseDataException(String message, Throwable cause) {
        super(message, cause);
    }
}