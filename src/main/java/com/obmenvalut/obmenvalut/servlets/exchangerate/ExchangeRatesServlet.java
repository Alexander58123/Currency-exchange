package com.obmenvalut.obmenvalut.servlets.exchangerate;

import com.obmenvalut.exeption.DaoException;
import com.obmenvalut.exeption.DublicateException;
import com.obmenvalut.exeption.NullException;
import com.obmenvalut.exeption.ValidationException;
import com.obmenvalut.obmenvalut.dao.ExchangeRatesDao;
import com.obmenvalut.obmenvalut.dto.exchangerate.ExchangeRateRequestDto;
import com.obmenvalut.obmenvalut.dto.exchangerate.ExchangeRateResponseDto;
import com.obmenvalut.obmenvalut.entity.ExchangeRates;
import com.obmenvalut.obmenvalut.error.ResponseError;
import com.obmenvalut.obmenvalut.mapper.exchangerate.ExchangeRateMapper;
import com.obmenvalut.obmenvalut.mapper.exchangerate.ExchangeRateRequestMapper;
import com.obmenvalut.obmenvalut.util.ResponseUtil;
import com.obmenvalut.obmenvalut.validator.ExchangeRatesRequestValidator;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

import static jakarta.servlet.http.HttpServletResponse.*;

@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends HttpServlet {

    private ExchangeRatesDao exchangeRatesDao = ExchangeRatesDao.getInstance();
    private ExchangeRateMapper exchangeRateMapper = ExchangeRateMapper.getInstance();
    private ExchangeRateRequestMapper exchangeRateRequestMapper = ExchangeRateRequestMapper.getInstance();
    private ExchangeRatesRequestValidator validator = ExchangeRatesRequestValidator.getInstance();


    //--------GET------------

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            List<ExchangeRateResponseDto> responseDtoList = getListExchangeRateResponseDto();
            ResponseUtil.responseListExchangeRate(responseDtoList, resp);
        } catch (DaoException e) {
            ResponseUtil.responseError(ResponseError.of(SC_INTERNAL_SERVER_ERROR, e.getMessage()), resp);
        }
    }

    private List<ExchangeRateResponseDto> getListExchangeRateResponseDto() throws DaoException {
        List<ExchangeRates> listExchangeRates = exchangeRatesDao.findAll();
        List<ExchangeRateResponseDto> responseDtoList = listExchangeRates
                .stream()
                .map(elem -> exchangeRateMapper.mapFrom(elem))
                .toList();
        return responseDtoList;
    }

    //--------POST------------

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        ExchangeRateRequestDto requestDto = new ExchangeRateRequestDto(
                req.getParameter("baseCurrencyCode").trim(),
                req.getParameter("targetCurrencyCode").trim(),
                req.getParameter("rate").trim()
        );

        try {
            validator.validateFields(requestDto);
            validator.validateCurrencyNull(requestDto);
            validator.validateDublicate(requestDto);
        } catch (ValidationException e) {
            ResponseUtil.responseError(ResponseError.of(SC_BAD_REQUEST, e.getMessage()), resp);
            return;
        } catch (NullException e) {
            ResponseUtil.responseError(ResponseError.of(SC_NOT_FOUND, e.getMessage()), resp);
            return;
        } catch (DublicateException e) {
            ResponseUtil.responseError(ResponseError.of(SC_CONFLICT, e.getMessage()), resp);
            return;
        }

        try {
            ExchangeRates requestExchangeRates = exchangeRateRequestMapper.mapFrom(requestDto);
            ExchangeRates saveExchangeRates = exchangeRatesDao.save(requestExchangeRates);
            ExchangeRateResponseDto responseDto = exchangeRateMapper.mapFrom(saveExchangeRates);
            ResponseUtil.responseExchangeRateCreate(responseDto, resp);
        } catch (ValidationException e) {
            ResponseUtil.responseError(ResponseError.of(SC_CONFLICT, e.getMessage()), resp);
        } catch (DaoException e) {
            ResponseUtil.responseError(ResponseError.of(SC_INTERNAL_SERVER_ERROR, e.getMessage()), resp);
        }

    }

}
