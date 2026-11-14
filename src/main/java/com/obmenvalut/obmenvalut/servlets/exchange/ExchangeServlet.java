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

import javax.swing.text.html.Option;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@WebServlet("/exchange")
public class ExchangeServlet extends HttpServlet {

    private CurrenciesDao currenciesDao = CurrenciesDao.getInstance();
    private CurrencyMapper currencyMapper = CurrencyMapper.getInstance();
    private ExchangeRatesDao exchangeRatesDao = ExchangeRatesDao.getInstance();
    private final String USD_CURRENCY = "USD";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException {
        ExcangeRequestDto parRequest = getParameters(req);

        try {
            // проверка параметров
            if (isBlank(parRequest.getFrom()) || isBlank(parRequest.getTo()) || isBlank(parRequest.getAmount())) {
                // кидаем что ошибка в параметрах
                throw new RuntimeException();
            }

            // 1. Получаем курс обмена
            ExchangeRates exchangeRates = findExchangeRate(parRequest)
                    .orElseThrow();

            // TODO здесь кофликт для кросс курса / обратный неверно отображается
            ExchangeResponseDto exchangeResponseDto = new ExchangeResponseDto(
                    currencyMapper.mapFrom(exchangeRates.getBaseCurrencyId()),
                    currencyMapper.mapFrom(exchangeRates.getTargetCurrencyId()),
                    exchangeRates.getRate(),
                    new BigDecimal(parRequest.getAmount()),
                    exchangeRates.getRate().multiply(new BigDecimal(parRequest.getAmount())));

            ResponseUtil.responseExchangeOk(exchangeResponseDto, resp);

        } catch (RuntimeException exception) {
            exception.getMessage();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // курс обмена (включает в себя 3 вида)
    private Optional<ExchangeRates> findExchangeRate(ExcangeRequestDto request) {
        Optional<ExchangeRates> directRate = findDirectRate(request);

        if (directRate.isPresent()) {
            return directRate;
        }

        Optional<ExchangeRates> reverseRate = findReverseRate(request);
        if (reverseRate.isPresent()) {
            return reverseRate;
        }

        return findCrossRate(request);
    }

    // поиск прямого курса
    private Optional<ExchangeRates> findDirectRate(ExcangeRequestDto parRequest) {
        Optional<ExchangeRates> result;
        try {
            result = exchangeRatesDao.findByCurrencyCode(parRequest.getFrom(), parRequest.getTo());
            ExchangeRates exchangeRates = new ExchangeRates(
                    result.get().getBaseCurrencyId(),
                    result.get().getTargetCurrencyId(),
                    result.get().getRate());
            return Optional.of(exchangeRates);
        } catch (Exception exception) {
            return Optional.empty();
        }
    }

    // обратный курс
    // TODO нужно местами поменять Currency
    private Optional<ExchangeRates> findReverseRate(ExcangeRequestDto parRequest) {
        Optional<ExchangeRates> result = null;
        try {
            result = exchangeRatesDao.findByCurrencyCode(parRequest.getTo(), parRequest.getFrom());
            result.get().setRate(BigDecimal.ONE.divide(result.get().getRate(), 4, RoundingMode.HALF_UP));
        } catch (Exception exception) {
            return Optional.empty();
        }
        return result;
    }

    // кросс-курс (USD мост)
    private Optional<ExchangeRates> findCrossRate(ExcangeRequestDto parRequest) {
        try {
            Optional<ExchangeRates> usdFromRate = exchangeRatesDao.findByCurrencyCode(USD_CURRENCY, parRequest.getFrom());
            Optional<ExchangeRates> usdToRate = exchangeRatesDao.findByCurrencyCode(USD_CURRENCY, parRequest.getTo());

            ExchangeRates baseExchangeRate = usdFromRate.get();
            ExchangeRates targetExchangeRate = usdToRate.get();

            ExchangeRates exchangeRates = new ExchangeRates(
                    baseExchangeRate.getTargetCurrencyId(),
                    targetExchangeRate.getTargetCurrencyId(),
                    calculateCrossRate(baseExchangeRate, targetExchangeRate));
            return Optional.of(exchangeRates);
        } catch (Exception exception) {
            return Optional.empty();
        }
    }

    private BigDecimal calculateCrossRate(ExchangeRates base, ExchangeRates target) {
        BigDecimal rateA = base.getRate();
        BigDecimal rateB = target.getRate();
        BigDecimal crossRate = rateB.divide(rateA, 4, RoundingMode.HALF_UP);
        return crossRate;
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
