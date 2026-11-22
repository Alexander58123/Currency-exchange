package com.obmenvalut.obmenvalut.servlets.exchangerate;

import com.obmenvalut.exeption.DaoException;
import com.obmenvalut.exeption.ValidationException;
import com.obmenvalut.obmenvalut.dao.ExchangeRatesDao;
import com.obmenvalut.obmenvalut.dto.exchangerate.ExchangeRateResponseDto;
import com.obmenvalut.obmenvalut.entity.ExchangeRates;
import com.obmenvalut.obmenvalut.error.ResponseError;
import com.obmenvalut.obmenvalut.mapper.exchangerate.ExchangeRateMapper;
import com.obmenvalut.obmenvalut.util.ResponseUtil;
import com.obmenvalut.obmenvalut.validator.ExchangeRateRequestValidate;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

import static jakarta.servlet.http.HttpServletResponse.*;

@WebServlet("/exchangeRate/*")
public class ExchangeRateServlet extends HttpServlet {

    private ExchangeRatesDao exchangeRatesDao = ExchangeRatesDao.getInstance();
    private ExchangeRateMapper exchangeRateMapper = ExchangeRateMapper.getInstance();
    private ExchangeRateRequestValidate valid = ExchangeRateRequestValidate.getInstance();

    // -------------------GET----------------------

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // проверка параметров
        try {
            valid.checkPathParameters(req);
        } catch (ValidationException e) {
            ResponseUtil.responseError(ResponseError.of(SC_BAD_REQUEST, e.getMessage()), resp);
            return;
        }

        try {
            ExchangeRateResponseDto exchangeRateResponseDto = getExchangeRateResponseDto(req);
            ResponseUtil.responseExchangeRateOk(exchangeRateResponseDto, resp);
        } catch (DaoException e) {
            ResponseUtil.responseError(ResponseError.of(SC_INTERNAL_SERVER_ERROR, e.getMessage()), resp);
        } catch (ValidationException e) {
            ResponseUtil.responseError(ResponseError.of(SC_NOT_FOUND, e.getMessage()), resp);
        }
    }


    private ExchangeRateResponseDto getExchangeRateResponseDto(HttpServletRequest req) throws DaoException, ValidationException {
        ExchangeRates exchangeRates =
                exchangeRatesDao.findByCurrencyCode(getBaseAndTargetCurrency(req)[0], getBaseAndTargetCurrency(req)[1]).get();

        ExchangeRateResponseDto exchangeRateResponseDto = exchangeRateMapper.mapFrom(exchangeRates);
        return exchangeRateResponseDto;

    }


    // -------------------PATCH----------------------

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // проверка параметров
        // TODO потом здесь кинем свое исключение
        valid.checkPathParameters(req);

        ExchangeRates updateExchangeRates =
                exchangeRatesDao.findByCurrencyCode(getBaseAndTargetCurrency(req)[0], getBaseAndTargetCurrency(req)[1]).get();
        updateExchangeRates.setRate(getRateParameters(req));
        exchangeRatesDao.update(updateExchangeRates);

        ExchangeRateResponseDto responseDto = exchangeRateMapper.mapFrom(updateExchangeRates);
        ResponseUtil.responseExchangeRateOk(responseDto, resp);
    }

    private String[] getBaseAndTargetCurrency(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        String strParameter = pathInfo.substring(pathInfo.indexOf("/") + 1);
        String[] twoСurrency = strParameter.split("(?<=\\G.{3})");
        return twoСurrency;
    }

    private BigDecimal getRateParameters(HttpServletRequest req) throws RuntimeException, IOException {
        StringBuilder stringBuilder = new StringBuilder();
        BufferedReader reader = req.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            stringBuilder.append(line);
        }
        String rateAllRate = stringBuilder.toString();
        String parRate = rateAllRate.substring(rateAllRate.indexOf("=") + 1);

        return BigDecimal.valueOf(Double.valueOf(parRate));
    }

    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String method = req.getMethod();
        if ("PATCH".equalsIgnoreCase(method)) {
            // кидаем на наш PATCH
            doPatch(req, resp);
        } else {
            // остальных методы (GET, POST, PUT...) отдаем управление стандартной логике
            super.service(req, resp);
        }
    }
}
