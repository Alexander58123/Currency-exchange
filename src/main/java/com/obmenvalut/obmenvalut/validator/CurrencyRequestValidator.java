package com.obmenvalut.obmenvalut.validator;

import com.obmenvalut.exeption.ValidationException;
import com.obmenvalut.obmenvalut.dto.currency.CurrencyRequestDto;
import com.obmenvalut.obmenvalut.dto.currency.CurrencyResponseDto;
import jakarta.servlet.http.HttpServletRequest;

public class CurrencyRequestValidator {

    private static final CurrencyRequestValidator INSTANCE = new CurrencyRequestValidator();

    public static CurrencyRequestValidator getInstance() {
        return INSTANCE;
    }

    public void validate(CurrencyRequestDto currencyRequestDto) throws ValidationException {
        if (currencyRequestDto.getCode().isBlank()) {
            throw new ValidationException("Отсутствует параметр: code");
        }
        if (currencyRequestDto.getName().isBlank()) {
            throw new ValidationException("Отсутствует параметр: name");
        }
        if (currencyRequestDto.getSign().isBlank()) {
            throw new ValidationException("Отсутствует параметр: sign");
        }
    }

    public void validateFind(CurrencyResponseDto currencyResponseDto) throws ValidationException {
        if (currencyResponseDto.getCode() != null) {
            throw new ValidationException("Такая валюта уже есть");
        }
    }

    public String checkPathParameters(HttpServletRequest req) throws ValidationException {
        String pathInfo = req.getPathInfo();
        String codeCurrency = pathInfo.substring(pathInfo.indexOf("/") + 1);
        if (codeCurrency.length() == 3) {
            return codeCurrency;
        } else {
            throw new ValidationException("Неверно указан код валюты");
        }
    }

    public void validateFindNameCurrency(CurrencyResponseDto currencyResponseDto) throws ValidationException {
        if (currencyResponseDto.getCode() == null) {
            throw new ValidationException("Указанная валюта не найдена");
        }
    }

    private CurrencyRequestValidator() {

    }
}
