package com.obmenvalut.obmenvalut.validator;

import com.obmenvalut.exeption.ValidationException;
import jakarta.servlet.http.HttpServletRequest;

public class ExchangeRateRequestValidate {

    private static final ExchangeRateRequestValidate INSTANCE = new ExchangeRateRequestValidate();

    public static ExchangeRateRequestValidate getInstance() {
        return INSTANCE;
    }

    public void checkPathParameters(HttpServletRequest req) throws ValidationException {
        String pathInfo = req.getPathInfo();
        String codeCurrencyes = pathInfo.substring(pathInfo.indexOf("/") + 1);
        if (codeCurrencyes.length() != 6) {
            throw new ValidationException("Коды валют пары не верно указаны (отсутствуют) в адресе");
        }
    }

    private ExchangeRateRequestValidate() {

    }
}
