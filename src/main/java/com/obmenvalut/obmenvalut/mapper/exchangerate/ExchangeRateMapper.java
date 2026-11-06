package com.obmenvalut.obmenvalut.mapper.exchangerate;

// из ExchangeRates в Dto

import com.obmenvalut.obmenvalut.dto.exchange.ExchangeRateResponseDto;
import com.obmenvalut.obmenvalut.entity.ExchangeRates;
import com.obmenvalut.obmenvalut.mapper.Mapper;

public class ExchangeRateMapper implements Mapper<ExchangeRates, ExchangeRateResponseDto> {

    private static ExchangeRateMapper INSTANCE = new ExchangeRateMapper();

    @Override
    public ExchangeRateResponseDto mapFrom(ExchangeRates exchangeRates) {
        return new ExchangeRateResponseDto(
                exchangeRates.getId(),
                exchangeRates.getBaseCurrencyId(),
                exchangeRates.getTargetCurrencyId(),
                exchangeRates.getRate()
        );
    }

    private ExchangeRateMapper() {
    }

    public static ExchangeRateMapper getInstance() {
        return INSTANCE;
    }
}
