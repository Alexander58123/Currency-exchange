package com.obmenvalut.obmenvalut.servlets.exchange;

import com.google.gson.Gson;
import com.obmenvalut.obmenvalut.dao.CurrenciesDao;
import com.obmenvalut.obmenvalut.dao.ExchangeRatesDao;
import com.obmenvalut.obmenvalut.dto.exchange.ExchangeResponseDto;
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

@WebServlet("/exchange")
public class ExchangeServlet extends HttpServlet {

    private CurrenciesDao currenciesDao = CurrenciesDao.getInstance();
    private ExchangeRatesDao exchangeRatesDao = ExchangeRatesDao.getInstance();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json; charset=UTF-8");
        String parFrom = req.getParameter("from");
        String parTo = req.getParameter("to");
        String parAmount = req.getParameter("amount");
        resp.setContentType("application/json; charset=UTF-8");

        try {
            List<ExchangeRates> listExchange = exchangeRatesDao.findAll();

            // 1. Пытаемся найти прямой курс (A -> B)
            if (!isBlank(parFrom) && !isBlank(parTo)) {
                for (int i = 0; i < listExchange.size(); i++) {
                    Currencies fromCurrencies = listExchange.get(i).getBaseCurrencyId();
                    Currencies toCurrencies = listExchange.get(i).getTargetCurrencyId();

                    if (fromCurrencies.getCode().equalsIgnoreCase(parFrom) &&
                            toCurrencies.getCode().equalsIgnoreCase(parTo)) {
                        ExchangeResponseDto exchangeResponseDto = new ExchangeResponseDto(
                                fromCurrencies,
                                toCurrencies,
                                listExchange.get(i).getRate(),
                                new BigDecimal(parAmount),
                                listExchange.get(i).getRate().multiply(new BigDecimal(parAmount))
                        );
                        PrintWriter writer = null;

                        writer = resp.getWriter();
                        Gson gson = new Gson();
                        String jsonResp = gson.toJson(exchangeResponseDto);
                        writer.write(jsonResp);
                    }
                }
            }
        } finally {

        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
