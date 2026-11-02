package com.obmenvalut.obmenvalut.servlets.currency;

import com.google.gson.Gson;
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

// TODO добавить (dto, валидацию, обработку ошибок, мапперы, фильтры сервлеты, утилитный по req и res)


@WebServlet("/currencies")
public class CurrenciesServlet extends HttpServlet {

    private CurrenciesDao currenciesDao = CurrenciesDao.getInstance();

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json; charset=UTF-8");
        List<Currencies> list = currenciesDao.findAll();
        Gson gson = new Gson();
        try (PrintWriter writer = resp.getWriter()) {
            String jsonResp = gson.toJson(list);
            writer.write(jsonResp);
        }
    }


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
        String parCode = req.getParameter("code");
        String parName = req.getParameter("name");
        String parSign = req.getParameter("sign");

        resp.setContentType("application/json; charset=UTF-8");

        try {
            if (isBlank(parCode) || isBlank(parName) || isBlank(parSign)) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Отсутствует нужное поле формы");
                return;
            }

            if (!isBlank(parCode)) {
                Currencies resCurrencies = currenciesDao.findByCode(parCode);
                if (resCurrencies != null && !isBlank(resCurrencies.getCode())) {
                    resp.sendError(HttpServletResponse.SC_CONFLICT, "Код валюты уже существует");
                    return;
                }
            }

            // бизнес-логика
            Currencies resCurrencies = currenciesDao.save(new Currencies(parCode, parName, parSign));

            // ответ
            resp.setStatus(HttpServletResponse.SC_CREATED);
            Gson gson = new Gson();
            String jsonResp = gson.toJson(resCurrencies);

            try (PrintWriter writer = resp.getWriter()) {
                writer.write(jsonResp);
            }

        } catch (IOException e) {
            e.printStackTrace();
            if (!resp.isCommitted()) {
                try {
                    resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервера");
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            }
        }

    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    @Override
    public void destroy() {

    }
}
