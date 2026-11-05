package com.obmenvalut.obmenvalut.validator;

import com.obmenvalut.obmenvalut.dto.currency.CurrencyRequestDto;
import com.obmenvalut.obmenvalut.dto.currency.CurrencyResponseDto;
import com.obmenvalut.obmenvalut.entity.Currencies;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class CurrencyRequestValidator {

    private static final CurrencyRequestValidator INSTANCE = new CurrencyRequestValidator();

    public static CurrencyRequestValidator getInstance() {
        return INSTANCE;
    }

    public void validate(CurrencyRequestDto currencyRequestDto, HttpServletResponse resp) {
        try {
            if (isBlank(currencyRequestDto.getCode())
                    || isBlank(currencyRequestDto.getName())
                    || isBlank(currencyRequestDto.getSign())) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Отсутствует нужное поле формы");
            }
        } catch (IOException e) {
            e.printStackTrace();
            if (!resp.isCommitted()) {
                try {
                    resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервера");
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            }
        }
    }

    public void validateFind(CurrencyResponseDto currencyResponseDto, HttpServletResponse resp) {
        if (currencyResponseDto != null && !isBlank(currencyResponseDto.getCode())) {
            try {
                resp.sendError(HttpServletResponse.SC_CONFLICT, "Код валюты уже существует");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();

    }

    private CurrencyRequestValidator() {

    }
}
