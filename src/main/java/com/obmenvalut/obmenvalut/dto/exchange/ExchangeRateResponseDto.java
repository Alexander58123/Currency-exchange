package com.obmenvalut.obmenvalut.dto.exchange;

import com.obmenvalut.obmenvalut.dto.currency.CurrencyResponseDto;
import com.obmenvalut.obmenvalut.entity.Currencies;

import java.math.BigDecimal;

public class ExchangeRateResponseDto {
    private int id;
    private CurrencyResponseDto baseCurrencyId;
    private CurrencyResponseDto targetCurrencyId;
    private BigDecimal rate;

    public ExchangeRateResponseDto(int id, CurrencyResponseDto baseCurrencyId, CurrencyResponseDto targetCurrencyId, BigDecimal rate) {
        this.id = id;
        this.baseCurrencyId = baseCurrencyId;
        this.targetCurrencyId = targetCurrencyId;
        this.rate = rate;
    }

    public int getId() {
        return id;
    }

    public CurrencyResponseDto getBaseCurrencyId() {
        return baseCurrencyId;
    }

    public CurrencyResponseDto getTargetCurrencyId() {
        return targetCurrencyId;
    }

    public BigDecimal getRate() {
        return rate;
    }
}
