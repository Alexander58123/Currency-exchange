package com.obmenvalut.obmenvalut.dao;

import com.obmenvalut.obmenvalut.entity.Currencies;
import com.obmenvalut.obmenvalut.entity.ExchangeRates;
import com.obmenvalut.obmenvalut.util.ConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ExchangeRatesDao {

    private static final ExchangeRatesDao INSTANCE = new ExchangeRatesDao();

    private ExchangeRatesDao() {

    }

    public static ExchangeRatesDao getInstance() {
        return INSTANCE;
    }

    private static final String FIND_ALL_SQL = """
            SELECT er.ID,
                   BaseCurrencyId,
                   TargetCurrencyId,
                   Rate,
                   C1.ID as base_currency_id, 
                   C1.Code as base_currency_code, 
                   C1.FullName as base_currency_full_name, 
                   C1.Sign as base_currency_sign,
                   C2.ID as target_currency_id,
                   C2.Code as target_currency_code,
                   C2.FullName as target_currency_full_name,
                   C2.Sign as target_currency_sign
                   FROM ExchangeRates AS er
            JOIN Currencies AS C1 on er.BaseCurrencyId = C1.ID
            JOIN Currencies AS C2 on er.TargetCurrencyId = C2.ID
            """;

    public List<ExchangeRates> findAll() {
        List<ExchangeRates> result = new ArrayList<>();
        try (Connection connection = ConnectionManager.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_ALL_SQL)) {
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                result.add(buldExchangeRates(resultSet));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private ExchangeRates buldExchangeRates(ResultSet resultSet) {
        try {
            Currencies baseCurrencies = new Currencies(
                    resultSet.getInt("base_currency_id"),
                    resultSet.getString("base_currency_code"),
                    resultSet.getString("base_currency_full_name"),
                    resultSet.getString("base_currency_sign")
            );

            Currencies targetCurrencies = new Currencies(
                    resultSet.getInt("target_currency_id"),
                    resultSet.getString("target_currency_code"),
                    resultSet.getString("target_currency_full_name"),
                    resultSet.getString("target_currency_sign")
            );

            ExchangeRates exchangeRates = new ExchangeRates(
                    resultSet.getInt("ID"),
                    baseCurrencies,
                    targetCurrencies,
                    resultSet.getBigDecimal("Rate")
            );
            return exchangeRates;
        } catch (SQLException exception) {
            throw new RuntimeException(exception);
        }

    }

}
