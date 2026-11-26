package com.obmenvalut.obmenvalut.servlets.exchangerate;

import com.obmenvalut.exeption.DaoException;
import com.obmenvalut.exeption.ValidationException;
import com.obmenvalut.obmenvalut.dao.ExchangeRatesDao;
import com.obmenvalut.obmenvalut.dto.exchangerate.ExchangeRateResponseDto;
import com.obmenvalut.obmenvalut.entity.ExchangeRates;
import com.obmenvalut.obmenvalut.error.ResponseError;
import com.obmenvalut.obmenvalut.mapper.exchangerate.ExchangeRateMapper;
import com.obmenvalut.obmenvalut.util.ResponseUtil;
import com.obmenvalut.obmenvalut.validator.ExchangeRateRequestValidator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import static jakarta.servlet.http.HttpServletResponse.*;

@WebServlet("/exchangeRate/*")
public class ExchangeRateServlet extends HttpServlet {

    private ExchangeRatesDao exchangeRatesDao = ExchangeRatesDao.getInstance();
    private ExchangeRateMapper exchangeRateMapper = ExchangeRateMapper.getInstance();
    private ExchangeRateRequestValidator valid = ExchangeRateRequestValidator.getInstance();

    // -------------------GET----------------------

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // проверка параметров
        try {
            valid.validatePathGet(req);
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
                exchangeRatesDao.findByCurrencyCode(valid.getCurrencyPath(req)[0], valid.getCurrencyPath(req)[1]).get();

        ExchangeRateResponseDto exchangeRateResponseDto = exchangeRateMapper.mapFrom(exchangeRates);
        return exchangeRateResponseDto;
    }

    // -------------------PATCH----------------------

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            valid.validatePathPatch(req);
        } catch (ValidationException e) {
            ResponseUtil.responseError(ResponseError.of(SC_BAD_REQUEST, e.getMessage()), resp);
            return;
        }

        ExchangeRates updateExchangeRates =
                exchangeRatesDao.findByCurrencyCode(valid.getCurrencyPath(req)[0], valid.getCurrencyPath(req)[1]).get();
        updateExchangeRates.setRate(ExchangeRateRequestValidator.getRate());
        exchangeRatesDao.update(updateExchangeRates);

        ExchangeRateResponseDto responseDto = exchangeRateMapper.mapFrom(updateExchangeRates);
        ResponseUtil.responseExchangeRateOk(responseDto, resp);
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
