package com.obmenvalut.obmenvalut.mapper.currency;

import com.obmenvalut.obmenvalut.dto.currency.CurrencyRequestDto;
import com.obmenvalut.obmenvalut.entity.Currencies;
import com.obmenvalut.obmenvalut.mapper.Mapper;

// из Dto в Currencies

public class CurrencyRequestMapper implements Mapper<CurrencyRequestDto, Currencies> {

    private static final CurrencyRequestMapper INSTANCE = new CurrencyRequestMapper();

    @Override
    public Currencies mapFrom(CurrencyRequestDto currencyRequestDto) {
        return new Currencies(
                currencyRequestDto.getCode(),
                currencyRequestDto.getName(),
                currencyRequestDto.getSign());
    }

    private CurrencyRequestMapper() {

    }

    public static CurrencyRequestMapper getInstance() {
        return INSTANCE;
    }
}
