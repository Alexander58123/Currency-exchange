package com.obmenvalut.obmenvalut.util;

import com.google.gson.Gson;
import com.obmenvalut.obmenvalut.dto.currency.CurrencyResponseDto;
import com.obmenvalut.obmenvalut.dto.exchange.ExchangeResponseDto;
import com.obmenvalut.obmenvalut.dto.exchangerate.ExchangeRateResponseDto;
import com.obmenvalut.obmenvalut.error.ResponseError;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import static jakarta.servlet.http.HttpServletResponse.SC_CREATED;
import static jakarta.servlet.http.HttpServletResponse.SC_OK;

public final class ResponseUtil {

    public static void responseList(List<CurrencyResponseDto> responseDtoList, HttpServletResponse resp)
            throws IOException {
        resp.setStatus(SC_OK);
        Gson gson = new Gson();
        PrintWriter writer = resp.getWriter();
        String jsonResp = gson.toJson(responseDtoList);
        writer.write(jsonResp);
    }

    public static void responseListExchangeRate(List<ExchangeRateResponseDto> responseDtoList, HttpServletResponse resp)
            throws IOException {
        resp.setStatus(SC_OK);
        Gson gson = new Gson();
        PrintWriter writer = resp.getWriter();
        String jsonResp = gson.toJson(responseDtoList);
        writer.write(jsonResp);
    }

    public static void responseCreate(CurrencyResponseDto currencyResponseDto, HttpServletResponse resp)
            throws IOException {
        resp.setStatus(SC_CREATED);
        Gson gson = new Gson();
        PrintWriter writer = resp.getWriter();
        String jsonResp = gson.toJson(currencyResponseDto);
        writer.write(jsonResp);
    }

    public static void responseOk(CurrencyResponseDto currencyResponseDto, HttpServletResponse resp)
            throws IOException {
        resp.setStatus(SC_OK);
        Gson gson = new Gson();
        PrintWriter writer = resp.getWriter();
        String jsonResp = gson.toJson(currencyResponseDto);
        writer.write(jsonResp);
    }

    public static void responseExchangeRateOk(ExchangeRateResponseDto exchangeRateResponseDto, HttpServletResponse resp)
            throws IOException {
        resp.setStatus(SC_OK);
        Gson gson = new Gson();
        PrintWriter writer = resp.getWriter();
        String jsonResp = gson.toJson(exchangeRateResponseDto);
        writer.write(jsonResp);
    }

    public static void responseExchangeRateCreate(ExchangeRateResponseDto exchangeRateResponseDto, HttpServletResponse resp)
            throws IOException {
        resp.setStatus(SC_CREATED);
        Gson gson = new Gson();
        PrintWriter writer = resp.getWriter();
        String jsonResp = gson.toJson(exchangeRateResponseDto);
        writer.write(jsonResp);
    }

    public static void responseExchangeOk(ExchangeResponseDto exchangeResponseDto, HttpServletResponse resp)
            throws IOException {
        resp.setStatus(SC_OK);
        Gson gson = new Gson();
        PrintWriter writer = resp.getWriter();
        String jsonResp = gson.toJson(exchangeResponseDto);
        writer.write(jsonResp);
    }

    public static void responseError(ResponseError responseError, HttpServletResponse resp) throws IOException {
        Gson gson = new Gson();
        PrintWriter writer = resp.getWriter();
        resp.setStatus(responseError.getCode());
        String jsonResp = gson.toJson(responseError.getMessage());
        writer.write(jsonResp);
    }

}
