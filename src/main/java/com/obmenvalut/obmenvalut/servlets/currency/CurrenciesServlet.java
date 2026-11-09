package com.obmenvalut.obmenvalut.servlets.currency;

import com.google.gson.Gson;
import com.obmenvalut.obmenvalut.dao.CurrenciesDao;
import com.obmenvalut.obmenvalut.dto.currency.CurrencyRequestDto;
import com.obmenvalut.obmenvalut.dto.currency.CurrencyResponseDto;
import com.obmenvalut.obmenvalut.entity.Currencies;
import com.obmenvalut.obmenvalut.mapper.currency.CurrencyMapper;
import com.obmenvalut.obmenvalut.mapper.currency.CurrencyRequestMapper;
import com.obmenvalut.obmenvalut.util.ResponseUtil;
import com.obmenvalut.obmenvalut.validator.CurrencyRequestValidator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

// TODO добавить (dto, валидацию, обработку ошибок, мапперы, валидация req и утилитный res)


@WebServlet("/currencies")
public class CurrenciesServlet extends HttpServlet {

    private CurrenciesDao currenciesDao = CurrenciesDao.getInstance();
    private CurrencyMapper currencyMapper = CurrencyMapper.getInstance();
    private CurrencyRequestMapper currencyRequestMapper = CurrencyRequestMapper.getInstance();
    private CurrencyRequestValidator currencyRequestValidator = CurrencyRequestValidator.getInstance();

    //--------GET------------

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<CurrencyResponseDto> listCurrencyResponseDto = getListCurrencyResponseDto();
        ResponseUtil.responseList(listCurrencyResponseDto, resp);
    }

    private List<CurrencyResponseDto> getListCurrencyResponseDto() throws RuntimeException {
        List<CurrencyResponseDto> responseDtoList = new ArrayList<>();
        List<Currencies> listCurrencies = currenciesDao.findAll();
        responseDtoList = listCurrencies
                .stream()
                .map(elem -> currencyMapper.mapFrom(elem))
                .toList();
        return responseDtoList;
    }

    //--------POST------------

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        CurrencyRequestDto paramCurrencyRequestDto = new CurrencyRequestDto(
                req.getParameter("name"),
                req.getParameter("code"),
                req.getParameter("sign")
        );
        // проверили полей запроса
        currencyRequestValidator.validate(paramCurrencyRequestDto, resp);

        // проверяем есть ли такой в бд
        Currencies findCurrencies = currenciesDao.findByCode(paramCurrencyRequestDto.getCode());
        currencyRequestValidator.validateFind(currencyMapper.mapFrom(findCurrencies), resp);
        // сохраняем в бд
        Currencies savedCurrencies = currenciesDao.save(currencyRequestMapper.mapFrom(paramCurrencyRequestDto));
        CurrencyResponseDto currencyResponseDto = currencyMapper.mapFrom(savedCurrencies);

        // ответ
        ResponseUtil.responseCreate(currencyResponseDto, resp);
    }

}
