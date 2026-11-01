package com.obmenvalut.obmenvalut.servlets;

import com.google.gson.Gson;
import com.obmenvalut.obmenvalut.HelloServlet;
import com.obmenvalut.obmenvalut.dao.CurrenciesDao;
import com.obmenvalut.obmenvalut.entity.Currencies;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/currency/*")
public class CurrencyServlet extends HttpServlet {

    private CurrenciesDao currenciesDao = CurrenciesDao.getInstance();

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
    }

    @Override
    // TODO обработать ошибки, если не найдено в базе, либо больше 3 символов
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json; charset=UTF-8");
        String pathInfo = req.getPathInfo();
        String currency = pathInfo.substring(pathInfo.indexOf("/") + 1);

        PrintWriter writer = null;
        try {
            writer = resp.getWriter();
            if (currency.length() != 3) {
                throw new ServletException("Неверно указана валюта");
            }
            Currencies findCurrency = currenciesDao.findByCode(currency);
            Gson gson = new Gson();
            String jsonResp = gson.toJson(findCurrency);
            writer.write(jsonResp);
        } catch (ServletException exception) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        } finally {
            assert writer != null;
            writer.close();
        }
    }

    @Override
    public void destroy() {

    }

}
