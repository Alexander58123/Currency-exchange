package com.obmenvalut.obmenvalut.servlets.currency;

import com.obmenvalut.exeption.DaoException;
import com.obmenvalut.exeption.ValidationException;
import com.obmenvalut.obmenvalut.dao.CurrenciesDao;
import com.obmenvalut.obmenvalut.dto.currency.CurrencyResponseDto;
import com.obmenvalut.obmenvalut.entity.Currencies;
import com.obmenvalut.obmenvalut.error.ResponseError;
import com.obmenvalut.obmenvalut.mapper.currency.CurrencyMapper;
import com.obmenvalut.obmenvalut.util.ResponseUtil;
import com.obmenvalut.obmenvalut.validator.CurrencyRequestValidator;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import static jakarta.servlet.http.HttpServletResponse.*;

// --------GET--------------

@WebServlet("/currency/*")
public class CurrencyServlet extends HttpServlet {

    private CurrenciesDao currenciesDao = CurrenciesDao.getInstance();
    private CurrencyMapper currencyMapper = CurrencyMapper.getInstance();
    private CurrencyRequestValidator validate = CurrencyRequestValidator.getInstance();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        String paramCodeCurrency;
        try {
            paramCodeCurrency = validate.checkPathParameters(req);
        } catch (ValidationException e) {
            ResponseUtil.responseError(ResponseError.of(SC_BAD_REQUEST, e.getMessage()), resp);
            return;
        }

        try {
            // смотрим в бд
            Currencies findCurrency = currenciesDao.findByCode(paramCodeCurrency);
            CurrencyResponseDto currencyResponseDto = currencyMapper.mapFrom(findCurrency);
            validate.validateFindNameCurrency(currencyResponseDto);
            // ответ
            ResponseUtil.responseOk(currencyResponseDto, resp);
        } catch (ValidationException e) {
            ResponseUtil.responseError(ResponseError.of(SC_NOT_FOUND, e.getMessage()), resp);
        } catch (DaoException e) {
            ResponseUtil.responseError(ResponseError.of(SC_INTERNAL_SERVER_ERROR, e.getMessage()), resp);
        }

    }

}
