package com.obmenvalut.obmenvalut.dto.exchangerate;

import com.obmenvalut.obmenvalut.dto.currency.CurrencyResponseDto;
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

    public void setId(int id) {
        this.id = id;
    }

    public Currencies getBaseCurrencyId() {
        return baseCurrencyId;
    }

    public void setBaseCurrencyId(Currencies baseCurrencyId) {
        this.baseCurrencyId = baseCurrencyId;
    }

    public Currencies getTargetCurrencyId() {
        return targetCurrencyId;
    }

    public void setTargetCurrencyId(Currencies targetCurrencyId) {
        this.targetCurrencyId = targetCurrencyId;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }
}
