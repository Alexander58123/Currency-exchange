package com.obmenvalut.obmenvalut.service;

import com.obmenvalut.exeption.ServiceException;
import com.obmenvalut.obmenvalut.dao.ExchangeRatesDao;
import com.obmenvalut.obmenvalut.dto.exchange.ExchangeRequestDto;
import com.obmenvalut.obmenvalut.dto.exchangerate.ExchangeRateResponseDto;
import com.obmenvalut.obmenvalut.entity.Currencies;
import com.obmenvalut.obmenvalut.entity.ExchangeRates;
import com.obmenvalut.obmenvalut.mapper.exchangerate.ExchangeRateMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

public class ExchangeService {

    private static final ExchangeService INSTANCE = new ExchangeService();

    private ExchangeRatesDao exchangeRatesDao = ExchangeRatesDao.getInstance();
    private ExchangeRateMapper exchangeRateMapper = ExchangeRateMapper.getInstance();
    private final String USD_CURRENCY = "USD";

    // курс обмена (включает в себя 3 вида)
    public ExchangeRateResponseDto findExchangeRate(ExchangeRequestDto request) throws ServiceException {
        ExchangeRateResponseDto exchangeRateResponseDto;

        Optional<ExchangeRates> directRate = findDirectRate(request);
        if (directRate.isPresent()) {
            exchangeRateResponseDto = exchangeRateMapper.mapFrom(directRate.get());
            return exchangeRateResponseDto;
        }

        Optional<ExchangeRates> reverseRate = findReverseRate(request);
        if (reverseRate.isPresent()) {
            exchangeRateResponseDto = exchangeRateMapper.mapFrom(reverseRate.get());
            return exchangeRateResponseDto;
        }

        Optional<ExchangeRates> crossRate = findCrossRate(request);
        if (crossRate.isPresent()) {
            exchangeRateResponseDto = exchangeRateMapper.mapFrom(findCrossRate(request).get());
            return exchangeRateResponseDto;
        } else {
            throw new ServiceException("Обменный курс для пары не найден (по всем из трёх сценариев)");
        }
    }

    // поиск прямого курса
    private Optional<ExchangeRates> findDirectRate(ExchangeRequestDto parRequest) {
        Optional<ExchangeRates> result;
        try {
            result = exchangeRatesDao.findByCurrencyCode(parRequest.getFrom(), parRequest.getTo());
            ExchangeRates exchangeRates = new ExchangeRates(
                    result.get().getBaseCurrencyId(),
                    result.get().getTargetCurrencyId(),
                    result.get().getRate());
            return Optional.of(exchangeRates);
        } catch (Exception exception) {
            return Optional.empty();
        }
    }

    // обратный курс
    private Optional<ExchangeRates> findReverseRate(ExchangeRequestDto parRequest) {
        Optional<ExchangeRates> result;
        try {
            result = exchangeRatesDao.findByCurrencyCode(parRequest.getTo(), parRequest.getFrom());
            result.get().setRate(BigDecimal.ONE.divide(result.get().getRate(), 4, RoundingMode.HALF_UP));
            // меняем местами
            Currencies saveBaseForReplace = result.get().getBaseCurrencyId();
            result.get().setBaseCurrencyId(result.get().getTargetCurrencyId());
            result.get().setTargetCurrencyId(saveBaseForReplace);
        } catch (Exception exception) {
            return Optional.empty();
        }
        return result;
    }

    // кросс-курс (USD мост)
    private Optional<ExchangeRates> findCrossRate(ExchangeRequestDto parRequest) {
        try {
            Optional<ExchangeRates> usdFromRate = exchangeRatesDao.findByCurrencyCode(USD_CURRENCY, parRequest.getFrom());
            Optional<ExchangeRates> usdToRate = exchangeRatesDao.findByCurrencyCode(USD_CURRENCY, parRequest.getTo());

            ExchangeRates baseExchangeRate = usdFromRate.get();
            ExchangeRates targetExchangeRate = usdToRate.get();

            ExchangeRates exchangeRates = new ExchangeRates(
                    baseExchangeRate.getTargetCurrencyId(),
                    targetExchangeRate.getTargetCurrencyId(),
                    calculateCrossRate(baseExchangeRate, targetExchangeRate));
            return Optional.of(exchangeRates);
        } catch (Exception exception) {
            return Optional.empty();
        }
    }

    private BigDecimal calculateCrossRate(ExchangeRates base, ExchangeRates target) {
        BigDecimal rateA = base.getRate();
        BigDecimal rateB = target.getRate();
        BigDecimal crossRate = rateB.divide(rateA, 4, RoundingMode.HALF_UP);
        return crossRate;
    }

    private ExchangeService() {

    }

    public static ExchangeService getInstance() {
        return INSTANCE;
    }
}
