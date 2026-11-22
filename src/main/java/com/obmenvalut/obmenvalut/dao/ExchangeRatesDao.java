package com.obmenvalut.obmenvalut.dao;

import com.obmenvalut.exeption.DaoException;
import com.obmenvalut.exeption.ValidationException;
import com.obmenvalut.obmenvalut.entity.Currencies;
import com.obmenvalut.obmenvalut.entity.ExchangeRates;
import com.obmenvalut.obmenvalut.util.ConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// по-умолчанию в методах в сигнатуре выбрасывается DaoException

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

    private static final String FINB_BY_ID = FIND_ALL_SQL +
            """
                    WHERE er.ID = ?
                    """;

    private static final String FIND_BY_CURRENCY_CODE_SQL = FIND_ALL_SQL +
            """
                    WHERE C1.Code = ? AND C2.Code = ?
                    """;

    private static final String SAVE_SQL = """
            INSERT INTO ExchangeRates (BaseCurrencyId, TargetCurrencyId, Rate)
            VALUES (
                    (SElECT id from Currencies WHERE Code = ?), 
                    (SELECT id from Currencies WHERE Code = ?), 
                    ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE ExchangeRates
                    SET Rate = ?
            WHERE ID = ?
            """;

    // Меняем на уровне объекта и отправляем в БД обновить
    public boolean update(ExchangeRates exchangeRates) {
        try (Connection connection = ConnectionManager.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(UPDATE_SQL)) {
            preparedStatement.setBigDecimal(1, exchangeRates.getRate());
            preparedStatement.setInt(2, exchangeRates.getId());
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException(e);
        }
    }

    // Добавление нового обменного курса
    public ExchangeRates save(ExchangeRates exchangeRates) {
        try (Connection connection = ConnectionManager.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SAVE_SQL, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setString(1, exchangeRates.getBaseCurrencyId().getCode());
            preparedStatement.setString(2, exchangeRates.getTargetCurrencyId().getCode());
            preparedStatement.setBigDecimal(3, exchangeRates.getRate());
            preparedStatement.executeUpdate();

            ResultSet generatedKeys = preparedStatement.getGeneratedKeys();
            if (generatedKeys.next()) {
                exchangeRates.setId(generatedKeys.getInt(1));
            }

        } catch (SQLException e) {
            throw new DaoException(e);
        }
        return exchangeRates;
    }

    // получаем по id
    public Optional<ExchangeRates> getById(int id) {
        try (Connection connection = ConnectionManager.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(FINB_BY_ID)) {
            preparedStatement.setInt(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return Optional.of(buldExchangeRates(resultSet));
            } else {
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException(e);
        }
    }

    // Получение списка всех обменных курсов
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
            throw new DaoException(e);
        }
    }

    // Получение конкретного обменного курса (валютная пара)
    public Optional<ExchangeRates> findByCurrencyCode(String baseCurrencyCode, String targetCurrencyCode) {
        try (Connection connection = ConnectionManager.openConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_CURRENCY_CODE_SQL)) {
            preparedStatement.setString(1, baseCurrencyCode);
            preparedStatement.setString(2, targetCurrencyCode);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                return Optional.of(buldExchangeRates(resultSet));
            } else {
                throw  new ValidationException("Обменный курс для пары не найден");
            }
        } catch (SQLException e) {
            throw new DaoException(e);
        }
    }

    // билд объекта ExchangeRates из ResultSet
    private ExchangeRates buldExchangeRates(ResultSet resultSet) throws SQLException {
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

        return new ExchangeRates(
                resultSet.getInt("ID"),
                baseCurrencies,
                targetCurrencies,
                resultSet.getBigDecimal("Rate")
        );
    }

}
