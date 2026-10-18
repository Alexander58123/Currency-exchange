package com.obmenvalut.obmenvalut.servlets;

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
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet("/currencies")
public class CurrenciesServlet extends HttpServlet {

    private CurrenciesDao currenciesDao = CurrenciesDao.getInstance();

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        List<Currencies> list = currenciesDao.findAll();
        Gson gson = new Gson();
        try (PrintWriter writer = resp.getWriter()) {
//            writer.write(list.toString());
            String jsonResp = gson.toJson(list);
            writer.write(jsonResp);
        }
    }

    @Override
    public void destroy() {

    }
}
