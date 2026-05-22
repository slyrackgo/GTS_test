package com.axelor.apps.currency.service;

import java.math.BigDecimal;
import java.util.Map;

public interface CurrencyRateService {
    void updateRates();
    

    Map<String, BigDecimal> convertFromKgs(double amountInKgs);
    

    BigDecimal convertFromKgsTo(double amountInKgs, String targetCurrency);
}