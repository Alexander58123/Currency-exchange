package com.obmenvalut.obmenvalut.validator;

import com.obmenvalut.exeption.ValidationException;
import jakarta.servlet.http.HttpServletRequest;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.regex.Pattern;

public class ExchangeRateRequestValidator {

    private static final ExchangeRateRequestValidator INSTANCE = new ExchangeRateRequestValidator();
    private static final Pattern CURRENCY_CODE = Pattern.compile("[A-Z]{6}");
    private static BigDecimal rate;

    public void validatePathGet(HttpServletRequest req) throws ValidationException {
        String pathInfo = req.getPathInfo();
        String codeCurrencies = pathInfo.substring(pathInfo.indexOf("/") + 1);
        if (!CURRENCY_CODE.matcher(codeCurrencies).matches()) {
            throw new ValidationException("Коды валют пары не верно указаны (отсутствуют) в адресе");
        }
    }

    public void validatePathPatch(HttpServletRequest req) throws ValidationException, IOException {
        String pathInfo = req.getPathInfo();
        String codeCurrencies = pathInfo.substring(pathInfo.indexOf("/") + 1);
        if (!CURRENCY_CODE.matcher(codeCurrencies).matches()) {
            throw new ValidationException("Коды валют пары не верно указаны (отсутствуют) в адресе");
        }

        String[] twoCurrency = getCurrencyPath(req);
        if (twoCurrency[0].equalsIgnoreCase(twoCurrency[1])) {
            throw new ValidationException("Base currency совпадает с target currency");
        }

        rate = getRateFields(req);
        if (rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Rate не является положительным числом");
        }

    }

    public BigDecimal getRateFields(HttpServletRequest req) throws IOException, NumberFormatException {
        StringBuilder stringBuilder = new StringBuilder();
        BufferedReader reader = req.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            stringBuilder.append(line);
        }
        String rateAllRate = stringBuilder.toString();
        String parRate = rateAllRate.substring(rateAllRate.indexOf("=") + 1);

        return new BigDecimal(parRate);
    }

    public String[] getCurrencyPath(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        String strParameter = pathInfo.substring(pathInfo.indexOf("/") + 1);
        String[] currencyReq = strParameter.split("(?<=\\G.{3})");
        return currencyReq;
    }

    private ExchangeRateRequestValidator() {

    }

    public static ExchangeRateRequestValidator getInstance() {
        return INSTANCE;
    }

    public static BigDecimal getRate() {
        return rate;
    }
}
