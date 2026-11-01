package com.obmenvalut.obmenvalut.servlets.exchangerate;

import com.google.gson.Gson;
import com.obmenvalut.obmenvalut.dao.CurrenciesDao;
import com.obmenvalut.obmenvalut.dao.ExchangeRatesDao;
import com.obmenvalut.obmenvalut.entity.Currencies;
import com.obmenvalut.obmenvalut.entity.ExchangeRates;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends HttpServlet {

    private CurrenciesDao currenciesDao = CurrenciesDao.getInstance();
    private ExchangeRatesDao exchangeRatesDao = ExchangeRatesDao.getInstance();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json; charset=UTF-8");
        List<ExchangeRates> list = exchangeRatesDao.findAll();
        Gson gson = new Gson();
        try (PrintWriter writer = resp.getWriter()) {
            String jsonResp = gson.toJson(list);
            writer.write(jsonResp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String parBase = req.getParameter("baseCurrencyCode");
        String parTarget = req.getParameter("targetCurrencyCode");
        String parRate = req.getParameter("rate");

        resp.setContentType("application/json; charset=UTF-8");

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
