package com.obmenvalut.obmenvalut.mapper.exchangerate;

// из ExchangeRates в Dto

import com.obmenvalut.obmenvalut.dto.exchangerate.ExchangeRateResponseDto;
import com.obmenvalut.obmenvalut.entity.ExchangeRates;
import com.obmenvalut.obmenvalut.mapper.Mapper;
import com.obmenvalut.obmenvalut.mapper.currency.CurrencyMapper;

public class ExchangeRateMapper implements Mapper<ExchangeRates, ExchangeRateResponseDto> {

    private static ExchangeRateMapper INSTANCE = new ExchangeRateMapper();
    private static CurrencyMapper currencyMapper = CurrencyMapper.getInstance();

    @Override
    public ExchangeRateResponseDto mapFrom(ExchangeRates exchangeRates) {
        return new ExchangeRateResponseDto(
                exchangeRates.getId(),
                currencyMapper.mapFrom(exchangeRates.getBaseCurrencyId()),
                currencyMapper.mapFrom(exchangeRates.getTargetCurrencyId()),
                exchangeRates.getRate()
        );
    }

    private ExchangeRateMapper() {
    }

    public static ExchangeRateMapper getInstance() {
        return INSTANCE;
    }
}
