package com.obmenvalut.obmenvalut.error;

public class ResponseError {
    final private int code;
    final private String message;

    public static ResponseError of(int code, String message) {
        return new ResponseError(code, message);
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    private ResponseError(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
