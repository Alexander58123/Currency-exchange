package com.obmenvalut.exeption;

public class NullException extends RuntimeException {

    public NullException(String errorMessage) {
        super(errorMessage);
    }
}
