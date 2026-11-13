package com.obmenvalut.obmenvalut.servlets.exchange;

import com.google.gson.Gson;
import com.obmenvalut.obmenvalut.dao.CurrenciesDao;
import com.obmenvalut.obmenvalut.dao.ExchangeRatesDao;
import com.obmenvalut.obmenvalut.dto.currency.CurrencyResponseDto;
import com.obmenvalut.obmenvalut.dto.exchange.ExcangeRequestDto;
import com.obmenvalut.obmenvalut.dto.exchange.ExchangeResponseDto;
import com.obmenvalut.obmenvalut.entity.Currencies;
import com.obmenvalut.obmenvalut.entity.ExchangeRates;
import com.obmenvalut.obmenvalut.mapper.currency.CurrencyMapper;
import com.obmenvalut.obmenvalut.util.ResponseUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@WebServlet("/exchange")
public class ExchangeServlet extends HttpServlet {

    private CurrenciesDao currenciesDao = CurrenciesDao.getInstance();
    private CurrencyMapper currencyMapper = CurrencyMapper.getInstance();
    private ExchangeRatesDao exchangeRatesDao = ExchangeRatesDao.getInstance();
    private final String USD = "USD";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ExcangeRequestDto parRequest = getParameters(req);

        try {
            // проверка параметров
            if (isBlank(parRequest.getFrom()) || isBlank(parRequest.getTo()) || isBlank(parRequest.getAmount())) {
                // кидаем что ошибка в параметрах
                throw new RuntimeException();
            }

            List<ExchangeRates> listExchange = exchangeRatesDao.findAll();

            for (int i = 0; i < listExchange.size(); i++) {
                CurrencyResponseDto fromCurrencies = currencyMapper.mapFrom(listExchange.get(i).getBaseCurrencyId());
                CurrencyResponseDto toCurrencies = currencyMapper.mapFrom(listExchange.get(i).getTargetCurrencyId());

                if (fromCurrencies.getCode().equalsIgnoreCase(parRequest.getFrom())) {
                    // 1. Прямой курс (A -> B)
                    if (toCurrencies.getCode().equalsIgnoreCase(parRequest.getTo())) {
                        ExchangeResponseDto exchangeResponseDto = new ExchangeResponseDto(
                                fromCurrencies,
                                toCurrencies,
                                listExchange.get(i).getRate(),
                                new BigDecimal(parRequest.getAmount()),
                                listExchange.get(i).getRate().multiply(new BigDecimal(parRequest.getAmount()))
                        );
                        ResponseUtil.responseExchangeOk(exchangeResponseDto, resp);
                        return;
                    }
                    // 2. Обратный курс (А <- B)
                } else if (fromCurrencies.getCode().equalsIgnoreCase(parRequest.getTo()) &&
                        toCurrencies.getCode().equalsIgnoreCase(parRequest.getFrom())) {
                    BigDecimal rate = BigDecimal.ONE.divide(listExchange.get(i).getRate(), 4,
                            RoundingMode.HALF_UP);
                    BigDecimal amount = new BigDecimal(parRequest.getAmount());
                    BigDecimal convertedAmount = rate.multiply(amount);

                    ExchangeResponseDto exchangeResponseDto = new ExchangeResponseDto(
                            fromCurrencies,
                            toCurrencies,
                            rate,
                            amount,
                            convertedAmount);
                    ResponseUtil.responseExchangeOk(exchangeResponseDto, resp);
                    return;
                }
            }

            // 3. Кросс-курс (USD-A и USD-B) -> AB
            ExchangeRates crossOne = null;
            ExchangeRates crossTwo = null;
            for (int i = 0; i < listExchange.size(); i++) {
                ExchangeRates currentExchangeRates = listExchange.get(i);

                if (crossOne == null) {
                    if (currentExchangeRates.getBaseCurrencyId().getCode().equalsIgnoreCase(USD) &&
                            currentExchangeRates.getTargetCurrencyId().getCode().equalsIgnoreCase(parRequest.getFrom())) {
                        crossOne = listExchange.get(i);
                    }
                }

                if (crossTwo == null) {
                    if (currentExchangeRates.getBaseCurrencyId().getCode().equalsIgnoreCase(USD) &&
                            currentExchangeRates.getTargetCurrencyId().getCode().equalsIgnoreCase(parRequest.getTo())) {
                        crossTwo = listExchange.get(i);
                    }
                }
            }
            BigDecimal amount = new BigDecimal(parRequest.getAmount());
            BigDecimal crossA = crossOne.getRate();
            BigDecimal crossB = crossTwo.getRate();
            BigDecimal crossRate = crossB.divide(crossA, 4, RoundingMode.HALF_UP);
            BigDecimal convertedAmount = crossRate.multiply(amount);
            ExchangeResponseDto exchangeResponseDto = new ExchangeResponseDto(
                    currencyMapper.mapFrom(crossOne.getTargetCurrencyId()),
                    currencyMapper.mapFrom(crossTwo.getTargetCurrencyId()),
                    crossRate,
                    amount,
                    convertedAmount);
            ResponseUtil.responseExchangeOk(exchangeResponseDto, resp);
            System.out.println("отработал кросс-курс");

        } catch (RuntimeException exception) {
            exception.getMessage();
        }
    }

    private static ExcangeRequestDto getParameters(HttpServletRequest req) {
        return new ExcangeRequestDto(
                req.getParameter("from"),
                req.getParameter("to"),
                req.getParameter("amount")
        );
    }

    private static boolean isBlank(String s) {
        return s.isBlank();
    }
}
