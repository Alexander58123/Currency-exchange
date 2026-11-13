package com.obmenvalut.obmenvalut.dto.exchangerate;

public class ExchangeRateRequestDto {
    private String baseCurrencyId;
    private String targetCurrencyId;
    private String rate;

    public ExchangeRateRequestDto(String baseCurrencyId, String targetCurrencyId, String rate) {
        this.baseCurrencyId = baseCurrencyId;
        this.targetCurrencyId = targetCurrencyId;
        this.rate = rate;
    }

    public String getBaseCurrencyId() {
        return baseCurrencyId;
    }

    public String getTargetCurrencyId() {
        return targetCurrencyId;
    }

    public String getRate() {
        return rate;
    }
}
