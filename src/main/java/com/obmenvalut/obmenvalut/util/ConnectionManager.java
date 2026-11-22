package com.obmenvalut.obmenvalut.util;

import com.obmenvalut.exeption.ConnectionManagerException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionManager {
    private static final String URL_KEY = "db.url";

    private ConnectionManager() {

    }

    public static Connection openConnection() {
        Connection connection = null;
        try {
            return connection =
                    DriverManager.getConnection(
                            PropertiesUtil.getValue(URL_KEY)
                    );
        } catch (SQLException e) {
            throw new ConnectionManagerException(e);
        }
    }
}
