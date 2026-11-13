package com.obmenvalut.obmenvalut.dto.exchange;

import com.obmenvalut.obmenvalut.dto.currency.CurrencyResponseDto;

import java.math.BigDecimal;

public class ExchangeResponseDto {
    private CurrencyResponseDto baseCurrencyId;
    private CurrencyResponseDto targetCurrencyId;
    private BigDecimal rate;
    private BigDecimal amount;
    private BigDecimal convertedAmount;

    public ExchangeResponseDto(CurrencyResponseDto baseCurrencyId, CurrencyResponseDto targetCurrencyId, BigDecimal rate, BigDecimal amount, BigDecimal convertedAmount) {
        this.baseCurrencyId = baseCurrencyId;
        this.targetCurrencyId = targetCurrencyId;
        this.rate = rate;
        this.amount = amount;
        this.convertedAmount = convertedAmount;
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

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getConvertedAmount() {
        return convertedAmount;
    }
}
