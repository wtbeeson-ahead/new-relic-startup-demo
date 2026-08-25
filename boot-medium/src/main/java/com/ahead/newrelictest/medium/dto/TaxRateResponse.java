package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.TaxRate;

import java.math.BigDecimal;

public record TaxRateResponse(
		Long id,
		String country,
		String stateProvince,
		String city,
		String taxType,
		BigDecimal rate,
		Boolean active
) {
	public static TaxRateResponse from(TaxRate taxRate) {
		return new TaxRateResponse(
				taxRate.getId(),
				taxRate.getCountry(),
				taxRate.getStateProvince(),
				taxRate.getCity(),
				taxRate.getTaxType(),
				taxRate.getRate(),
				taxRate.getActive()
		);
	}
}
