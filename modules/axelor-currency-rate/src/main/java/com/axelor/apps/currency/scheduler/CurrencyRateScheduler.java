package com.axelor.apps.currency.scheduler;

import com.axelor.apps.currency.service.CurrencyRateService;
import com.google.inject.Inject;



public class CurrencyRateScheduler {

    @Inject
    private CurrencyRateService currencyRateService;

    public void run() {
        currencyRateService.updateRates();
    }
}