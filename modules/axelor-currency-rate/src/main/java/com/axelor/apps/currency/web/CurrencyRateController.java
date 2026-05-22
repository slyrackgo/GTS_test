package com.axelor.apps.currency.web;

import com.axelor.apps.currency.service.CurrencyRateService;
import com.axelor.rpc.ActionRequest;
import com.axelor.rpc.ActionResponse;
import com.google.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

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


    public void convertFromKgs(ActionRequest request, ActionResponse response) {
        try {
            Double amountInKgs = (Double) request.getContext().get("amountInKgs");
            
            if (amountInKgs == null || amountInKgs <= 0) {
                response.setError("Пожалуйста, введите положительное значение в KGS");
                return;
            }
            
            Map<String, BigDecimal> result = currencyRateService.convertFromKgs(amountInKgs);
            
            if (result.isEmpty()) {
                response.setAlert("Курсы валют не найдены. Выполните обновление курсов.");
                return;
            }
            
            Map<String, Object> data = new HashMap<>();
            data.put("amountInKgs", amountInKgs);
            data.put("conversions", result);
            
            response.setValue("result", data);
            response.setStatus(0);
            log.info("Конвертация {} KGS = {}", amountInKgs, result);
            
        } catch (Exception e) {
            log.error("Ошибка при конвертации валют: {}", e.getMessage(), e);
            response.setError("Ошибка при конвертации валют: " + e.getMessage());
        }
    }


    public void convertFromKgsTo(ActionRequest request, ActionResponse response) {
        try {
            Double amountInKgs = (Double) request.getContext().get("amountInKgs");
            String targetCurrency = (String) request.getContext().get("targetCurrency");
            
            if (amountInKgs == null || amountInKgs <= 0) {
                response.setError("Пожалуйста, введите положительное значение в KGS");
                return;
            }
            
            if (targetCurrency == null || targetCurrency.trim().isEmpty()) {
                response.setError("Пожалуйста, выберите целевую валюту");
                return;
            }
            
            BigDecimal result = currencyRateService.convertFromKgsTo(amountInKgs, targetCurrency.toUpperCase());
            
            if (result == null) {
                response.setError("Курс не найден для валюты: " + targetCurrency);
                return;
            }
            
            Map<String, Object> data = new HashMap<>();
            data.put("amountInKgs", amountInKgs);
            data.put("targetCurrency", targetCurrency.toUpperCase());
            data.put("convertedAmount", result);
            
            response.setValue("result", data);
            response.setStatus(0);
            log.info("Конвертация: {} KGS = {} {}", amountInKgs, result, targetCurrency);
            
        } catch (Exception e) {
            log.error("Ошибка при конвертации валют: {}", e.getMessage(), e);
            response.setError("Ошибка при конвертации валют: " + e.getMessage());
        }
    }
}
