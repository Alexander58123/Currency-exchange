package com.obmenvalut.obmenvalut.mapper.exchangerate;

/* из DTO -> ExchangeRate
здесь есть обращение к БД currenciesDao
TODO здедать проверки и прокинуть exeption
 */


import com.obmenvalut.exeption.DaoException;
import com.obmenvalut.obmenvalut.dao.CurrenciesDao;
import com.obmenvalut.obmenvalut.dto.exchangerate.ExchangeRateRequestDto;
import com.obmenvalut.obmenvalut.entity.ExchangeRates;
import com.obmenvalut.obmenvalut.mapper.Mapper;

import java.math.BigDecimal;

public class ExchangeRateRequestMapper implements Mapper<ExchangeRateRequestDto, ExchangeRates> {

    private static final ExchangeRateRequestMapper INSTANCE = new ExchangeRateRequestMapper();
    private CurrenciesDao currenciesDao = CurrenciesDao.getInstance();

    @Override
    public ExchangeRates mapFrom(ExchangeRateRequestDto exchangeRateRequestDto) throws DaoException {
        return new ExchangeRates(
                currenciesDao.findByCode(exchangeRateRequestDto.getBaseCurrencyId()),
                currenciesDao.findByCode(exchangeRateRequestDto.getTargetCurrencyId()),
                BigDecimal.valueOf(Double.valueOf(exchangeRateRequestDto.getRate()))
                );
    }

    private ExchangeRateRequestMapper() {}

    public static ExchangeRateRequestMapper getInstance() {
        return INSTANCE;
    }
}
