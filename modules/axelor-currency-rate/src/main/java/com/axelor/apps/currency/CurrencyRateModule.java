package com.axelor.apps.currency;

import com.axelor.apps.currency.db.repo.CurrencyRateRepository;
import com.axelor.apps.currency.service.CurrencyRateService;
import com.axelor.apps.currency.service.CurrencyRateServiceImpl;
import com.axelor.apps.currency.web.CurrencyRateController;
import com.axelor.db.JpaModule;

public class CurrencyRateModule extends JpaModule {

    public CurrencyRateModule(String jpaUnit) {
        super(jpaUnit);
    }

    @Override
    protected void configure() {
        super.configure();
        bind(CurrencyRateService.class).to(CurrencyRateServiceImpl.class);
        bind(CurrencyRateRepository.class);
        bind(CurrencyRateController.class);
    }
}