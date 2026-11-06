package com.obmenvalut.obmenvalut.servlets.currency;

import com.google.gson.Gson;
import com.obmenvalut.obmenvalut.dao.CurrenciesDao;
import com.obmenvalut.obmenvalut.dto.currency.CurrencyResponseDto;
import com.obmenvalut.obmenvalut.entity.Currencies;
import com.obmenvalut.obmenvalut.mapper.currency.CurrencyMapper;
import com.obmenvalut.obmenvalut.util.ResponseUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/currency/*")
public class CurrencyServlet extends HttpServlet {

    private CurrenciesDao currenciesDao = CurrenciesDao.getInstance();
    private CurrencyMapper currencyMapper = CurrencyMapper.getInstance();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String paramCodeCurrency = checkPathParameters(req);

        try {
            // неверный параметр
            if (paramCodeCurrency.isEmpty()) {
                throw new ServletException("Неверно указана валюта");
            }
            // смотрим в бд
            Currencies findCurrency = currenciesDao.findByCode(paramCodeCurrency);
            CurrencyResponseDto currencyResponseDto = currencyMapper.mapFrom(findCurrency);
            // ответ
            ResponseUtil.responseOk(currencyResponseDto, resp);
        } catch (ServletException exception) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private String checkPathParameters(HttpServletRequest req) {
        String strEmpty = "";
        String pathInfo = req.getPathInfo();
        String codeCurrency = pathInfo.substring(pathInfo.indexOf("/") + 1);
        if (codeCurrency.length() == 3) {
            return codeCurrency;
        } else {
            return strEmpty;
        }
    }


}
