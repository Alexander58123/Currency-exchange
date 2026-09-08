package com.obmenvalut.obmenvalut;

import com.obmenvalut.obmenvalut.util.ConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ConnectionDB {

    public static void main(String[] args) throws SQLException {
        insertValueUsers(5, "Олег", 21);
        insertValueUsers(6, "Матвей", 17);
    }

    private static void insertValueUsers(Integer id, String name, Integer age) throws SQLException {
        String sql = """
                INSERT INTO Users (Id, Name, Age)
                VALUES
                (?, ?, ?)
                """;
        try (Connection connection = ConnectionManager.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, id);
            preparedStatement.setString(2, name);
            preparedStatement.setInt(3, age);
            preparedStatement.executeUpdate();
        }
    }
}
