package com.obmenvalut.obmenvalut.servlets.exchangerate;

import com.google.gson.Gson;
import com.obmenvalut.obmenvalut.dao.ExchangeRatesDao;
import com.obmenvalut.obmenvalut.dto.exchange.ExchangeRateResponseDto;
import com.obmenvalut.obmenvalut.entity.ExchangeRates;
import com.obmenvalut.obmenvalut.mapper.exchangerate.ExchangeRateMapper;
import com.obmenvalut.obmenvalut.util.ResponseUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;

@WebServlet("/exchangeRate/*")
public class ExchangeRateServlet extends HttpServlet {

    private ExchangeRatesDao exchangeRatesDao = ExchangeRatesDao.getInstance();
    private ExchangeRateMapper exchangeRateMapper = ExchangeRateMapper.getInstance();

    // -------------------GET----------------------

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // проверка параметров
        // TODO потом здесь кинем свое исключение
        if (!checkPathParameters(req)) {
            throw new RuntimeException();
        }

        ExchangeRateResponseDto exchangeRateResponseDto = getExchangeRateResponseDto(req);
        ResponseUtil.responseExchangeRateOk(exchangeRateResponseDto, resp);
    }

    private ExchangeRateResponseDto getExchangeRateResponseDto(HttpServletRequest req) throws RuntimeException {
        String pathInfo = req.getPathInfo();
        String codeCurrencyes = pathInfo.substring(pathInfo.indexOf("/") + 1);
        String[] twoСurrency = codeCurrencyes.split("(?<=\\G.{3})");
        ExchangeRates exchangeRates = exchangeRatesDao.findByCurrencyCode(twoСurrency[0], twoСurrency[1]).get();
        ExchangeRateResponseDto exchangeRateResponseDto = exchangeRateMapper.mapFrom(exchangeRates);
        return exchangeRateResponseDto;
    }

    private boolean checkPathParameters(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        String codeCurrencyes = pathInfo.substring(pathInfo.indexOf("/") + 1);
        return (codeCurrencyes.length() == 6) ? true : false;
    }


    // -------------------PATCH----------------------

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        String strParameter = pathInfo.substring(pathInfo.indexOf("/") + 1);
        String[] twoСurrency = strParameter.split("(?<=\\G.{3})");

        StringBuilder stringBuilder = new StringBuilder();
        BufferedReader reader = req.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            stringBuilder.append(line);
        }
        String rateAllRate = stringBuilder.toString();
        String parRate = rateAllRate.substring(rateAllRate.indexOf("=") + 1);

        System.out.println(parRate);

        // ответ
        PrintWriter writer = null;
        try {
            writer = resp.getWriter();
            ExchangeRates updateExchangeRates = exchangeRatesDao.findByCurrencyCode(twoСurrency[0], twoСurrency[1]).get();
            updateExchangeRates.setRate(BigDecimal.valueOf(Double.valueOf(parRate)));
            exchangeRatesDao.update(updateExchangeRates);

            Gson gson = new Gson();
            String jsonResp = gson.toJson(updateExchangeRates);
            writer.write(jsonResp);
        } finally {
            assert writer != null;
            writer.close();
        }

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
