package com.obmenvalut.obmenvalut.dto.exchange;

import com.obmenvalut.obmenvalut.entity.Currencies;

import java.math.BigDecimal;

public class ExchangeResponseDto {

    private Currencies baseCurrencies;
    private Currencies targetCurrencies;
    private BigDecimal rate;
    private BigDecimal amout;
    private BigDecimal convertedAmount;

    public ExchangeResponseDto(Currencies baseCurrencies, Currencies targetCurrencies, BigDecimal rate, BigDecimal amout, BigDecimal convertedAmount) {
        this.baseCurrencies = baseCurrencies;
        this.targetCurrencies = targetCurrencies;
        this.rate = rate;
        this.amout = amout;
        this.convertedAmount = convertedAmount;
    }

    public Currencies getBaseCurrencies() {
        return baseCurrencies;
    }

    public void setBaseCurrencies(Currencies baseCurrencies) {
        this.baseCurrencies = baseCurrencies;
    }

    public Currencies getTargetCurrencies() {
        return targetCurrencies;
    }

    public void setTargetCurrencies(Currencies targetCurrencies) {
        this.targetCurrencies = targetCurrencies;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public BigDecimal getAmout() {
        return amout;
    }

    public void setAmout(BigDecimal amout) {
        this.amout = amout;
    }

    public BigDecimal getConvertedAmount() {
        return convertedAmount;
    }

    public void setConvertedAmount(BigDecimal convertedAmount) {
        this.convertedAmount = convertedAmount;
    }
}
