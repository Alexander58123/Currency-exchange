package com.obmenvalut.obmenvalut.validator;

import com.obmenvalut.obmenvalut.dto.currency.CurrencyRequestDto;
import com.obmenvalut.obmenvalut.dto.exchange.ExchangeRateRequestDto;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class ExchangeRateRequestValidator {

    private static final ExchangeRateRequestValidator INSTANCE = new ExchangeRateRequestValidator();

    public static ExchangeRateRequestValidator getInstance() {
        return INSTANCE;
    }

    public void validate(ExchangeRateRequestDto exchangeRateRequestDto, HttpServletResponse resp) {
        try {
            if (isBlank(exchangeRateRequestDto.getBaseCurrencyId())
                    || isBlank(exchangeRateRequestDto.getTargetCurrencyId())
                    || isBlank(exchangeRateRequestDto.getRate())) {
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


    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private ExchangeRateRequestValidator() {

    }
}
