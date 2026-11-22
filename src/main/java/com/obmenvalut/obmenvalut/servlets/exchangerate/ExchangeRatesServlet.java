package com.obmenvalut.obmenvalut.servlets.exchangerate;

import com.obmenvalut.exeption.DaoException;
import com.obmenvalut.obmenvalut.dao.CurrenciesDao;
import com.obmenvalut.obmenvalut.dao.ExchangeRatesDao;
import com.obmenvalut.obmenvalut.dto.exchangerate.ExchangeRateRequestDto;
import com.obmenvalut.obmenvalut.dto.exchangerate.ExchangeRateResponseDto;
import com.obmenvalut.obmenvalut.entity.ExchangeRates;
import com.obmenvalut.obmenvalut.error.ResponseError;
import com.obmenvalut.obmenvalut.mapper.exchangerate.ExchangeRateMapper;
import com.obmenvalut.obmenvalut.mapper.exchangerate.ExchangeRateRequestMapper;
import com.obmenvalut.obmenvalut.util.ResponseUtil;
import com.obmenvalut.obmenvalut.validator.ExchangeRateRequestValidator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

import static jakarta.servlet.http.HttpServletResponse.SC_INTERNAL_SERVER_ERROR;

@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends HttpServlet {

    private ExchangeRatesDao exchangeRatesDao = ExchangeRatesDao.getInstance();
    private ExchangeRateMapper exchangeRateMapper = ExchangeRateMapper.getInstance();
    private ExchangeRateRequestMapper exchangeRateRequestMapper = ExchangeRateRequestMapper.getInstance();
    private ExchangeRateRequestValidator exchangeRateRequestValidator = ExchangeRateRequestValidator.getInstance();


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
        ExchangeRateRequestDto exchangeRateRequestDto = new ExchangeRateRequestDto(
                req.getParameter("baseCurrencyCode"),
                req.getParameter("targetCurrencyCode"),
                req.getParameter("rate")
        );

        // проверили полей запроса
        exchangeRateRequestValidator.validate(exchangeRateRequestDto, resp);

        // получаем и маппим (внутри маппера работа с БД !)
        // TODO добавить проверки для маппера ниже
        try {
            ExchangeRates requestExchangeRates = exchangeRateRequestMapper.mapFrom(exchangeRateRequestDto);
            // сохраняем в бд
            ExchangeRates saveExchangeRates = exchangeRatesDao.save(requestExchangeRates);
            // конвертим обратно в DTO для ответа
            ExchangeRateResponseDto responseDto = exchangeRateMapper.mapFrom(saveExchangeRates);
            // ответ
            ResponseUtil.responseExchangeRateCreate(responseDto, resp);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }

    }

}
