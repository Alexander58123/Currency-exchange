package com.obmenvalut.obmenvalut.mapper.currency;

import com.obmenvalut.obmenvalut.dto.currency.CurrencyResponseDto;
import com.obmenvalut.obmenvalut.entity.Currencies;
import com.obmenvalut.obmenvalut.mapper.Mapper;

// из Currencies в Dto

public class CurrencyMapper implements Mapper<Currencies, CurrencyResponseDto> {

    private static final CurrencyMapper INSTANCE = new CurrencyMapper();

    @Override
    public CurrencyResponseDto mapFrom(Currencies currencies) {
        return new CurrencyResponseDto(
                currencies.getId(),
                currencies.getCode(),
                currencies.getFullName(),
                currencies.getSign());
    }

    private CurrencyMapper() {

    }

    public static CurrencyMapper getInstance() {
        return INSTANCE;
    }
}
