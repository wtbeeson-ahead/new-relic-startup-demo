package com.ahead.newrelictest.medium.util;

import com.ahead.newrelictest.medium.entity.Currency;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

public class CurrencyConverter {

	private static final Map<Currency, BigDecimal> USD_EXCHANGE_RATES = new HashMap<>();

	static {
		USD_EXCHANGE_RATES.put(Currency.USD, BigDecimal.ONE);
		USD_EXCHANGE_RATES.put(Currency.EUR, new BigDecimal("0.92"));
		USD_EXCHANGE_RATES.put(Currency.GBP, new BigDecimal("0.79"));
		USD_EXCHANGE_RATES.put(Currency.JPY, new BigDecimal("149.50"));
		USD_EXCHANGE_RATES.put(Currency.CAD, new BigDecimal("1.36"));
	}

	public static BigDecimal convert(BigDecimal amount, Currency fromCurrency, Currency toCurrency) {
		if (fromCurrency == toCurrency) {
			return amount;
		}

		BigDecimal amountInUSD = amount.divide(USD_EXCHANGE_RATES.get(fromCurrency), 4, RoundingMode.HALF_UP);

		return amountInUSD.multiply(USD_EXCHANGE_RATES.get(toCurrency))
				.setScale(2, RoundingMode.HALF_UP);
	}

	public static BigDecimal getExchangeRate(Currency fromCurrency, Currency toCurrency) {
		if (fromCurrency == toCurrency) {
			return BigDecimal.ONE;
		}

		BigDecimal fromRate = USD_EXCHANGE_RATES.get(fromCurrency);
		BigDecimal toRate = USD_EXCHANGE_RATES.get(toCurrency);

		return toRate.divide(fromRate, 4, RoundingMode.HALF_UP);
	}
}
