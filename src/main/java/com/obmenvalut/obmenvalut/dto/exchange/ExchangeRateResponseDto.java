package com.obmenvalut.obmenvalut.dto.exchange;

import com.obmenvalut.obmenvalut.entity.Currencies;

import java.math.BigDecimal;

public class ExchangeRateResponseDto {
    private int id;
    private Currencies baseCurrencyId;
    private Currencies targetCurrencyId;
    private BigDecimal rate;

    public ExchangeRateResponseDto(int id, Currencies baseCurrencyId, Currencies targetCurrencyId, BigDecimal rate) {
        this.id = id;
        this.baseCurrencyId = baseCurrencyId;
        this.targetCurrencyId = targetCurrencyId;
        this.rate = rate;
    }

    public int getId() {
        return id;
    }

    public Currencies getBaseCurrencyId() {
        return baseCurrencyId;
    }

    public Currencies getTargetCurrencyId() {
        return targetCurrencyId;
    }

    public BigDecimal getRate() {
        return rate;
    }
}
