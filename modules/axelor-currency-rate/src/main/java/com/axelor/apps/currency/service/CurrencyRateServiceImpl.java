package com.axelor.apps.currency.service;

import com.axelor.apps.currency.db.repo.CurrencyRateRepository;

import com.axelor.apps.currency.db.CurrencyRate;
import com.axelor.db.Query;
import com.google.inject.Inject;
import com.google.inject.persist.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CurrencyRateServiceImpl implements CurrencyRateService {

    private static final Logger log = LoggerFactory.getLogger(CurrencyRateServiceImpl.class);
    private static final String API_URL = "https://www.nbkr.kg/XML/daily.xml";

    @Inject
    private CurrencyRateRepository currencyRateRepository;

    @Override
    @Transactional
    public void updateRates() {
        try {
            log.info("Загрузка курсов валют с НБКР!");

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            try (InputStream is = new URL(API_URL).openStream()) {
                Document doc = builder.parse(is);

                String dateStr = doc.getDocumentElement().getAttribute("Date");
                LocalDate rateDate = LocalDate.parse(dateStr,
                        DateTimeFormatter.ofPattern("dd.MM.yyyy"));

                NodeList currencies = doc.getElementsByTagName("Currency");
                int updated = 0, created = 0;

                for (int i = 0; i < currencies.getLength(); i++) {
                    Element el = (Element) currencies.item(i);

                    String code = el.getAttribute("ISOCode");
                    String name = getTagValue(el, "Description");
                    int nominal = Integer.parseInt(getTagValue(el, "Nominal"));
                    BigDecimal rate = new BigDecimal(
                            getTagValue(el, "Value").replace(",", "."));

                    CurrencyRate existing =
                            Query.of(CurrencyRate.class)
                                    .filter("self.rateDate = :date AND self.code = :code")
                                    .bind("date", rateDate)
                                    .bind("code", code)
                                    .fetchOne();

                    if (existing != null) {
                        existing.setRate(rate);
                        existing.setNominal(nominal);
                        existing.setName(name);
                        currencyRateRepository.save(existing);
                        updated++;
                    } else {
                        CurrencyRate cr = new CurrencyRate();
                        cr.setCode(code);
                        cr.setName(name);
                        cr.setNominal(nominal);
                        cr.setRate(rate);
                        cr.setRateDate(rateDate);
                        currencyRateRepository.save(cr);
                        created++;
                    }
                }
                log.info("Готово. Создано: {}, обновлено: {}", created, updated);
            }
        } catch (Exception e) {
            log.error("Ошибка загрузки курсов: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    private String getTagValue(Element el, String tagName) {
        NodeList list = el.getElementsByTagName(tagName);
        if (list.getLength() > 0) {
            return list.item(0).getTextContent().trim();
        }
        return "";
    }
}