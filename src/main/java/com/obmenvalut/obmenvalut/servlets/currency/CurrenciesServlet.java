package com.obmenvalut.obmenvalut.servlets.currency;

import com.obmenvalut.exeption.DaoException;
import com.obmenvalut.exeption.ValidationException;
import com.obmenvalut.obmenvalut.dao.CurrenciesDao;
import com.obmenvalut.obmenvalut.dto.currency.CurrencyRequestDto;
import com.obmenvalut.obmenvalut.dto.currency.CurrencyResponseDto;
import com.obmenvalut.obmenvalut.entity.Currencies;
import com.obmenvalut.obmenvalut.error.ResponseError;
import com.obmenvalut.obmenvalut.mapper.currency.CurrencyMapper;
import com.obmenvalut.obmenvalut.mapper.currency.CurrencyRequestMapper;
import com.obmenvalut.obmenvalut.util.ResponseUtil;
import com.obmenvalut.obmenvalut.validator.CurrencyRequestValidator;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import static jakarta.servlet.http.HttpServletResponse.*;


import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/currencies")
public class CurrenciesServlet extends HttpServlet {

    private CurrenciesDao currenciesDao = CurrenciesDao.getInstance();
    private CurrencyMapper currencyMapper = CurrencyMapper.getInstance();
    private CurrencyRequestMapper currencyRequestMapper = CurrencyRequestMapper.getInstance();
    private CurrencyRequestValidator validate = CurrencyRequestValidator.getInstance();

    //--------GET------------

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<CurrencyResponseDto> listCurrencyResponseDto = getListCurrencyResponseDto(resp);
        ResponseUtil.responseList(listCurrencyResponseDto, resp);
    }

    private List<CurrencyResponseDto> getListCurrencyResponseDto(HttpServletResponse resp) throws IOException {
        List<CurrencyResponseDto> responseDtoList = new ArrayList<>();
        try {
            List<Currencies> listCurrencies = currenciesDao.findAll();
            responseDtoList = listCurrencies
                    .stream()
                    .map(elem -> currencyMapper.mapFrom(elem))
                    .toList();
        } catch (DaoException e) {
            ResponseUtil.responseError(ResponseError.of(SC_INTERNAL_SERVER_ERROR, e.getMessage()), resp);
        }
        return responseDtoList;
    }

    //--------POST------------

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        CurrencyRequestDto paramRequest = new CurrencyRequestDto(
                req.getParameter("name"),
                req.getParameter("code"),
                req.getParameter("sign")
        );
        // проверили поля запроса
        try {
            validate.validate(paramRequest);
        } catch (ValidationException e) {
            ResponseUtil.responseError(ResponseError.of(SC_BAD_REQUEST, e.getMessage()), resp);
            return;
        } catch (DaoException e) {
            ResponseUtil.responseError(ResponseError.of(SC_INTERNAL_SERVER_ERROR, e.getMessage()), resp);
            return;
        }

        // проверяем есть ли такой в бд
        try {
            Currencies findCurrencies = currenciesDao.findByCode(paramRequest.getCode());
            validate.validateFind(currencyMapper.mapFrom(findCurrencies));
        } catch (ValidationException e) {
            ResponseUtil.responseError(ResponseError.of(SC_CONFLICT, e.getMessage()), resp);
            return;
        } catch (DaoException e) {
            ResponseUtil.responseError(ResponseError.of(SC_INTERNAL_SERVER_ERROR, e.getMessage()), resp);
            return;
        }

        // сохраняем в бд
        try {
            Currencies savedCurrencies = currenciesDao.save(currencyRequestMapper.mapFrom(paramRequest));
            CurrencyResponseDto currencyResponseDto = currencyMapper.mapFrom(savedCurrencies);
            ResponseUtil.responseCreate(currencyResponseDto, resp);
        } catch (DaoException e) {
            ResponseUtil.responseError(ResponseError.of(SC_INTERNAL_SERVER_ERROR, e.getMessage()), resp);
        }

    }

}
