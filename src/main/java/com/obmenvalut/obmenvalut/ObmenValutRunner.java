package com.obmenvalut.obmenvalut;

import com.obmenvalut.obmenvalut.dao.CurrenciesDao;
import com.obmenvalut.obmenvalut.dao.ExchangeRatesDao;
import com.obmenvalut.obmenvalut.entity.Currencies;
import com.obmenvalut.obmenvalut.entity.ExchangeRates;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class ObmenValutRunner {

    public static void main(String[] args) {
//        getExchange();
//        updateExchange();
//        exchangeSave();
//        exchangeGetCode();
//        exchangeGetAll();
//        addCurrencies();
        selectAll();
//        findCode();

    }

    private static void getExchange() {
        ExchangeRatesDao exchangeRatesDao = ExchangeRatesDao.getInstance();
        Optional<ExchangeRates> exchangeRates = exchangeRatesDao.getById(9);
        System.out.println(exchangeRates.get());
    }

    private static void updateExchange() {
        ExchangeRatesDao exchangeRatesDao = ExchangeRatesDao.getInstance();
        Optional<ExchangeRates> exchangeRates = exchangeRatesDao.findByCurrencyCode("USD", "RUB");
        exchangeRates.get().setRate(BigDecimal.valueOf(84.9));
        exchangeRatesDao.update(exchangeRates.get());
    }

    private static void exchangeSave() {
        ExchangeRatesDao exchangeRatesDao = ExchangeRatesDao.getInstance();
        CurrenciesDao currenciesDao = CurrenciesDao.getInstance();

        ExchangeRates exchangeRates =
                new ExchangeRates(currenciesDao.findByCode("CZK"), currenciesDao.findByCode("INR"), BigDecimal.valueOf(4.33));
        System.out.println(exchangeRatesDao.save(exchangeRates));
    }

    private static void exchangeGetCode() {
        ExchangeRatesDao exchangeRatesDao = ExchangeRatesDao.getInstance();
        Optional<ExchangeRates> exchangeRates = exchangeRatesDao.findByCurrencyCode("USD", "RUB");
        System.out.println(exchangeRates.get());
    }

    private static void exchangeGetAll() {
        ExchangeRatesDao exchangeRatesDao = ExchangeRatesDao.getInstance();
        List<ExchangeRates> listResult = exchangeRatesDao.findAll();
        for (ExchangeRates exchangeRates : listResult) {
            System.out.println(exchangeRates);
        }
    }

    private static void findCode() {
        CurrenciesDao currenciesDao = CurrenciesDao.getInstance();
        Currencies currencies = currenciesDao.findByCode("CZK");
        System.out.println(currencies);
    }

    private static void addCurrencies() {
        Currencies currencies = new Currencies();
        currencies.setCode("MOTO");
        currencies.setFullName("Motorola");
        currencies.setSign(";)");

        CurrenciesDao currenciesDao = CurrenciesDao.getInstance();
        currenciesDao.save(currencies);
    }

    private static void selectAll() {
        CurrenciesDao currenciesDao = CurrenciesDao.getInstance();
        List<Currencies> list = currenciesDao.findAll();
        for (int i = 0; i < list.size(); i++) {
            System.out.println(list.get(i));
        }
    }
}
