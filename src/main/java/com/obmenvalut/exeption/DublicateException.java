package com.obmenvalut.exeption;

public class DublicateException extends RuntimeException{

    public DublicateException(String errorMessage) {
        super(errorMessage);
    }
}
