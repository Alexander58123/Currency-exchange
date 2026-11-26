package com.obmenvalut.obmenvalut.validator;

import com.obmenvalut.exeption.ValidationException;
import com.obmenvalut.obmenvalut.dto.exchange.ExchangeRequestDto;
import jakarta.servlet.http.HttpServletRequest;

import java.util.regex.Pattern;

public class ExchangeRequestValidator {

    private static final ExchangeRequestValidator INSTANCE = new ExchangeRequestValidator();
    private static final Pattern CURRENCY_CODE = Pattern.compile("[A-Z]{3}");
    private static final Pattern AMOUNT_CODE = Pattern.compile("^\\d+([.,]\\d+)?$");

    public void validatePath(HttpServletRequest req) throws ValidationException {
        String reqBase = req.getParameter("from");
        String reqTarget = req.getParameter("to");
        String amount = req.getParameter("amount");

        if ((reqBase == null || reqBase.isEmpty())
                || (reqTarget == null || reqTarget.isEmpty())
                || (amount == null || amount.isEmpty())) {
            throw new ValidationException("Один или несколько обязательных GET параметров отсутствуют в адресе");
        }

        if (!CURRENCY_CODE.matcher(reqBase).matches()
                || !CURRENCY_CODE.matcher(reqTarget).matches()
                || !AMOUNT_CODE.matcher(amount).matches()) {
            throw new ValidationException("Коды валют или число не верно указаны в адресе");
        }

        if (reqBase.equalsIgnoreCase(reqTarget)) {
            throw new ValidationException("Base currency совпадает с target currency");
        }
    }




    private ExchangeRequestValidator() {

    }

    public static ExchangeRequestValidator getInstance() {
        return INSTANCE;
    }
}
