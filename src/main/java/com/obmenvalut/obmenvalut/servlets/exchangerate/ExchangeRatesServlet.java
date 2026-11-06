package com.obmenvalut.obmenvalut.servlets.exchangerate;

import com.google.gson.Gson;
import com.obmenvalut.obmenvalut.dao.CurrenciesDao;
import com.obmenvalut.obmenvalut.dao.ExchangeRatesDao;
import com.obmenvalut.obmenvalut.dto.currency.CurrencyResponseDto;
import com.obmenvalut.obmenvalut.dto.exchange.ExchangeRateResponseDto;
import com.obmenvalut.obmenvalut.entity.Currencies;
import com.obmenvalut.obmenvalut.entity.ExchangeRates;
import com.obmenvalut.obmenvalut.mapper.exchangerate.ExchangeRateMapper;
import com.obmenvalut.obmenvalut.util.ResponseUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends HttpServlet {

    private CurrenciesDao currenciesDao = CurrenciesDao.getInstance();
    private ExchangeRatesDao exchangeRatesDao = ExchangeRatesDao.getInstance();
    private ExchangeRateMapper exchangeRateMapper = ExchangeRateMapper.getInstance();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        List<ExchangeRateResponseDto> responseDtoList = getListExchangeRateResponseDto();
        ResponseUtil.responseListExchangeRate(responseDtoList, resp);
    }

    private List<ExchangeRateResponseDto> getListExchangeRateResponseDto() {
        List<ExchangeRates> listExchangeRates = exchangeRatesDao.findAll();
        List<ExchangeRateResponseDto> responseDtoList = listExchangeRates
                .stream()
                .map(elem -> exchangeRateMapper.mapFrom(elem))
                .toList();
        return responseDtoList;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String parBase = req.getParameter("baseCurrencyCode");
        String parTarget = req.getParameter("targetCurrencyCode");
        String parRate = req.getParameter("rate");

        if (isBlank(parBase) || isBlank(parTarget) || isBlank(parRate)) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Отсутствует нужное поле формы");
            return;
        }

//        if (!isBlank(parCode)) {
//            Currencies resCurrencies = currenciesDao.findByCode(parCode);
//            if (resCurrencies != null && !isBlank(resCurrencies.getCode())) {
//                resp.sendError(HttpServletResponse.SC_CONFLICT, "Код валюты уже существует");
//                return;
//            }
//        }
        Currencies baseCurrencies = currenciesDao.findByCode(parBase);
        Currencies targetCurrencies = currenciesDao.findByCode(parTarget);
        BigDecimal rate = BigDecimal.valueOf(Double.valueOf(parRate));
        ExchangeRates newExchangeRates =
                exchangeRatesDao.save(new ExchangeRates(baseCurrencies, targetCurrencies, rate));

        // ответ
        resp.setStatus(HttpServletResponse.SC_CREATED);
        Gson gson = new Gson();
        String jsonResp = gson.toJson(newExchangeRates);

        try (PrintWriter writer = resp.getWriter()) {
            writer.write(jsonResp);
        }

    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

}
