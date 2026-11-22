package com.obmenvalut.exeption;

import java.sql.SQLException;

public class DaoException extends RuntimeException {
    private static final String INTERNAL_SERVER_ERROR = "Внутренняя ошибка сервера";

    public DaoException(SQLException exception) {
        super(INTERNAL_SERVER_ERROR, exception);
    }

    public DaoException(String message) {
        super(message);
    }

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
