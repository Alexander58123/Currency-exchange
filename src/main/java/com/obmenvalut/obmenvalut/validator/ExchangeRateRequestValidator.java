package com.obmenvalut.obmenvalut.validator;

import com.obmenvalut.exeption.DaoException;
import com.obmenvalut.exeption.DublicateException;
import com.obmenvalut.exeption.NullException;
import com.obmenvalut.exeption.ValidationException;
import com.obmenvalut.obmenvalut.dao.CurrenciesDao;
import com.obmenvalut.obmenvalut.dao.ExchangeRatesDao;
import com.obmenvalut.obmenvalut.dto.exchangerate.ExchangeRateRequestDto;
import com.obmenvalut.obmenvalut.entity.Currencies;
import com.obmenvalut.obmenvalut.entity.ExchangeRates;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public class ExchangeRateRequestValidator {

    private static final ExchangeRateRequestValidator INSTANCE = new ExchangeRateRequestValidator();
    private final ExchangeRatesDao exchangeRatesDao = ExchangeRatesDao.getInstance();
    private final CurrenciesDao currenciesDao = CurrenciesDao.getInstance();
    private static final Pattern CURRENCY_CODE = Pattern.compile("[A-Za-z]{3}");

    public static ExchangeRateRequestValidator getInstance() {
        return INSTANCE;
    }

    public void validateFields(ExchangeRateRequestDto dto) throws ValidationException {
        BigDecimal rate = new BigDecimal(dto.getRate());
        if (dto.getBaseCurrencyId().isBlank()
                || dto.getTargetCurrencyId().isBlank()
                || dto.getRate().isBlank()) {
            throw new ValidationException("Отсутствует нужное поле формы");
        }
        if (!CURRENCY_CODE.matcher(dto.getBaseCurrencyId()).matches() ||
                (!CURRENCY_CODE.matcher(dto.getTargetCurrencyId()).matches())) {
            throw new ValidationException("Некорректый код Currency");
        }
        if (dto.getBaseCurrencyId().equalsIgnoreCase(dto.getTargetCurrencyId())) {
            throw new ValidationException("Base currency совпадает с target currency");
        }
        if (rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Rate не является положительным числом");
        }
    }

    public void validateCurrencyNull(ExchangeRateRequestDto dto) throws NullException {
        try {
            Currencies currenciesBase = currenciesDao.findByCode(dto.getBaseCurrencyId());
            Currencies currenciesTarget = currenciesDao.findByCode(dto.getTargetCurrencyId());
            if (currenciesBase.isEmpty() || currenciesTarget.isEmpty()) {
                throw new NullException("Одна (или обе) валюта из валютной пары не существует в БД");
            }
        } catch (DaoException e) {
            throw new NullException("Одна (или обе) валюта из валютной пары не существует в БД");
        }
    }

    public void validateDublicate(ExchangeRateRequestDto dto) throws DublicateException {
        try {
            exchangeRatesDao.findByCurrencyCode(dto.getBaseCurrencyId(), dto.getTargetCurrencyId()).get();
            throw new DublicateException("Валютная пара с таким кодом уже существует");
        } catch (ValidationException e) {

        }
    }

    private ExchangeRateRequestValidator() {

    }
}
