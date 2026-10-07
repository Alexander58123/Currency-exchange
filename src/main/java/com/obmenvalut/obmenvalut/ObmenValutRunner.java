package com.obmenvalut.obmenvalut;

import com.obmenvalut.obmenvalut.dao.CurrenciesDao;
import com.obmenvalut.obmenvalut.dao.ExchangeRatesDao;
import com.obmenvalut.obmenvalut.entity.Currencies;
import com.obmenvalut.obmenvalut.entity.ExchangeRates;

import java.util.List;

public class ObmenValutRunner {

    public static void main(String[] args) {
        exchangeGetAll();
//        addCurrencies();
//        selectAll();
//        findCode();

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
