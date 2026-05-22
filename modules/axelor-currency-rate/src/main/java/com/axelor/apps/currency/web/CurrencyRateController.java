package com.axelor.apps.currency.web;

import com.axelor.apps.currency.service.CurrencyRateService;
import com.google.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CurrencyRateController {

    private static final Logger log = LoggerFactory.getLogger(CurrencyRateController.class);

    @Inject
    private CurrencyRateService currencyRateService;

    public void updateRates() {
        long startTime = System.currentTimeMillis();
        try {
            log.info("Обновлено!");
            currencyRateService.updateRates();
            long duration = System.currentTimeMillis() - startTime;
            log.info("Обновление курса валюты успешно завершено. {} ms", duration);
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("Ошибка обновления курсов валют после {} ms", duration, e);
            throw new RuntimeException("Не удалось обновить курсы валют: " + e.getMessage(), e);
        }
    }
}
