package com.obmenvalut.obmenvalut.servlets.exchange;

import com.obmenvalut.exeption.DaoException;
import com.obmenvalut.exeption.ServiceException;
import com.obmenvalut.exeption.ValidationException;
import com.obmenvalut.obmenvalut.dto.exchange.ExchangeRequestDto;
import com.obmenvalut.obmenvalut.dto.exchange.ExchangeRequestDto;
import com.obmenvalut.obmenvalut.dto.exchange.ExchangeResponseDto;
import com.obmenvalut.obmenvalut.dto.exchangerate.ExchangeRateResponseDto;
import com.obmenvalut.obmenvalut.error.ResponseError;
import com.obmenvalut.obmenvalut.mapper.currency.CurrencyMapper;
import com.obmenvalut.obmenvalut.mapper.currency.CurrencyRequestMapper;
import com.obmenvalut.obmenvalut.service.ExchangeService;
import com.obmenvalut.obmenvalut.util.ResponseUtil;
import com.obmenvalut.obmenvalut.validator.ExchangeRequestValidator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

import static jakarta.servlet.http.HttpServletResponse.*;

@WebServlet("/exchange")
public class ExchangeServlet extends HttpServlet {

    private CurrencyMapper currencyMapper = CurrencyMapper.getInstance();
    private ExchangeService exchangeService = ExchangeService.getInstance();
    private ExchangeRequestValidator validator = ExchangeRequestValidator.getInstance();

    //--------GET------------

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        try {
            validator.validatePath(req);
        } catch (ValidationException e) {
            ResponseUtil.responseError(ResponseError.of(SC_BAD_REQUEST, e.getMessage()), resp);
            return;
        }

        try {
            ExchangeRequestDto parRequest = getParameters(req);
            ExchangeRateResponseDto exchangeRateResponseDto = exchangeService.findExchangeRate(parRequest);

            ExchangeResponseDto exchangeResponseDto = new ExchangeResponseDto(
                    exchangeRateResponseDto.getBaseCurrencyId(),
                    exchangeRateResponseDto.getTargetCurrencyId(),
                    exchangeRateResponseDto.getRate(),
                    new BigDecimal(parRequest.getAmount()),
                    exchangeRateResponseDto.getRate().multiply(new BigDecimal(parRequest.getAmount())));

            ResponseUtil.responseExchangeOk(exchangeResponseDto, resp);

        } catch (ServiceException e) {
            ResponseUtil.responseError(ResponseError.of(SC_NOT_FOUND, e.getMessage()), resp);
        } catch (DaoException e) {
            ResponseUtil.responseError(ResponseError.of(SC_INTERNAL_SERVER_ERROR, e.getMessage()), resp);
        }
    }

    private static ExchangeRequestDto getParameters(HttpServletRequest req) {
        return new ExchangeRequestDto(
                req.getParameter("from"),
                req.getParameter("to"),
                req.getParameter("amount")
        );
    }

}
