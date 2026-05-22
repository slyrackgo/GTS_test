package com.axelor.apps.currency.service;

import com.axelor.apps.currency.db.repo.CurrencyRateService;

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
import java.math.RoundingMode;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class CurrencyRateServiceImpl implements CurrencyRateService {

    private static final Logger log = LoggerFactory.getLogger(CurrencyRateServiceImpl.class);
    private static final String API_URL = "https://www.nbkr.kg/XML/daily.xml";

    @Override
    @Transactional
    public void updateRates() {
        try {
            log.info("Loading currency rates from NBKR...");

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

                    CurrencyRate existing = Query.of(CurrencyRate.class)
                            .filter("self.rateDate = :date AND self.code = :code")
                            .bind("date", rateDate)
                            .bind("code", code)
                            .fetchOne();

                    if (existing != null) {
                        existing.setRate(rate);
                        existing.setNominal(nominal);
                        existing.setName(name);
                        existing.save();
                        updated++;
                    } else {
                        CurrencyRate cr = new CurrencyRate();
                        cr.setCode(code);
                        cr.setName(name);
                        cr.setNominal(nominal);
                        cr.setRate(rate);
                        cr.setRateDate(rateDate);
                        cr.save();
                        created++;
                    }
                }
                log.info("Done. Created: {}, Updated: {}", created, updated);
            }
        } catch (Exception e) {
            log.error("Error loading currency rates: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Map<String, BigDecimal> convertFromKgs(double amountInKgs) {
        return Map.of();
    }

    @Override
    public BigDecimal convertFromKgsTo(double amountInKgs, String targetCurrency) {
        return null;
    }

    private String getTagValue(Element el, String tagName) {
        NodeList list = el.getElementsByTagName(tagName);
        if (list.getLength() > 0) {
            return list.item(0).getTextContent().trim();
        }
        return "";
    }
}