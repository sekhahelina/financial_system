package finance.service;

import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class CurrencyConverter {

    private static final Map<String, Double> RATES_TO_UAH = Map.of(
            "UAH", 1.0,
            "USD", 43.8,
            "EUR", 50.6,
            "GBP", 58.5
    );

    public Double convert(Double amount, String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) return amount;

        Double fromRate = RATES_TO_UAH.get(fromCurrency);
        Double toRate   = RATES_TO_UAH.get(toCurrency);

        if (fromRate == null || toRate == null) {
            throw new IllegalArgumentException(
                    "Невідома валюта: " + fromCurrency + " або " + toCurrency
            );
        }

        Double amountInUAH = amount * fromRate;
        Double result = amountInUAH / toRate;
        return Math.round(result * 100.0) / 100.0;
    }
}