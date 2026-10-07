package com.obmenvalut.obmenvalut.dao;

import com.obmenvalut.obmenvalut.entity.Currencies;
import com.obmenvalut.obmenvalut.util.ConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CurrenciesDao {

    private static final CurrenciesDao INSTANCE = new CurrenciesDao();

    private CurrenciesDao() {

    }

    public static CurrenciesDao getInstance() {
        return INSTANCE;
    }

    private static final String SAVE_SQL = """
            INSERT INTO Currencies (Code, FullName, Sign)
            VALUES (?, ?, ?)
            """;

    private static final String FIND_BY_ALL = """
            SELECT ID, 
                   Code, 
                   FullName, 
                   Sign 
                   from Currencies
            """;

    private static final String FIND_BY_CODE = """
            SELECT ID, 
                   Code, 
                   FullName, 
                   Sign 
                   from Currencies
            WHERE Code = ?
            """;

    // TODO обернуть что возвращаю Currencies в Optional
    public Currencies findByCode(String code) {
        Currencies currencies = null;
        try (Connection connection = ConnectionManager.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_CODE)) {
            preparedStatement.setString(1, code);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                currencies = buildCurrencies(resultSet);
            } else {
                currencies = new Currencies();
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return currencies;
    }

    public List<Currencies> findAll() {
        try (Connection connection = ConnectionManager.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_ALL);) {
            ResultSet resultSet = preparedStatement.executeQuery();
            List<Currencies> listResult = new ArrayList<>();
            while (resultSet.next()) {
                listResult.add(buildCurrencies(resultSet));
            }
            return listResult;
        } catch (SQLException exception) {
            throw new RuntimeException(exception);
        }
    }

    public Currencies save(Currencies currencies) {
        try (Connection connection = ConnectionManager.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SAVE_SQL,
                     Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setString(1, currencies.getCode());
            preparedStatement.setString(2, currencies.getFullName());
            preparedStatement.setString(3, currencies.getSign());
            preparedStatement.executeUpdate();

            ResultSet generatedKeys = preparedStatement.getGeneratedKeys();
            if (generatedKeys.next()) {
                currencies.setId(generatedKeys.getInt(1));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return currencies;
    }

    // собираем все столбцы в объект для SELECT запроса
    private Currencies buildCurrencies(ResultSet resultSet) {
        try {
            return new Currencies(
                    resultSet.getInt("ID"),
                    resultSet.getString("Code"),
                    resultSet.getString("FullName"),
                    resultSet.getString("Sign"));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
