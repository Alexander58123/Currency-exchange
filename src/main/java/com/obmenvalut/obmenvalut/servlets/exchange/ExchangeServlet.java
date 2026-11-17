package com.obmenvalut.obmenvalut.servlets.exchange;

import com.obmenvalut.obmenvalut.dto.exchange.ExcangeRequestDto;
import com.obmenvalut.obmenvalut.dto.exchange.ExchangeResponseDto;
import com.obmenvalut.obmenvalut.dto.exchangerate.ExchangeRateResponseDto;
import com.obmenvalut.obmenvalut.mapper.currency.CurrencyMapper;
import com.obmenvalut.obmenvalut.mapper.currency.CurrencyRequestMapper;
import com.obmenvalut.obmenvalut.service.ExchangeService;
import com.obmenvalut.obmenvalut.util.ResponseUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/exchange")
public class ExchangeServlet extends HttpServlet {

    private CurrencyMapper currencyMapper = CurrencyMapper.getInstance();
    private ExchangeService exchangeService = ExchangeService.getInstance();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException {
        ExcangeRequestDto parRequest = getParameters(req);

        try {
            // проверка параметров
            if (isBlank(parRequest.getFrom()) || isBlank(parRequest.getTo()) || isBlank(parRequest.getAmount())) {
                // кидаем что ошибка в параметрах
                throw new RuntimeException();
            }

            // Получаем курс обмена (service)
            ExchangeRateResponseDto exchangeRateResponseDto = exchangeService.findExchangeRate(parRequest);

            ExchangeResponseDto exchangeResponseDto = new ExchangeResponseDto(
                    exchangeRateResponseDto.getBaseCurrencyId(),
                    exchangeRateResponseDto.getTargetCurrencyId(),
                    exchangeRateResponseDto.getRate(),
                    new BigDecimal(parRequest.getAmount()),
                    exchangeRateResponseDto.getRate().multiply(new BigDecimal(parRequest.getAmount())));

            ResponseUtil.responseExchangeOk(exchangeResponseDto, resp);

        } catch (RuntimeException exception) {
            exception.getMessage();
        } catch (IOException e) {
            throw new RuntimeException(e);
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
