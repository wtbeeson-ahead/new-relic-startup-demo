package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.dto.MarketingCampaignRequest;
import com.ahead.newrelictest.complex.service.CampaignService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/marketing")
public class MarketingController {

	private final CampaignService campaignService;

	public MarketingController(CampaignService campaignService) {
		this.campaignService = campaignService;
	}

	@PostMapping("/campaigns")
	@ResponseStatus(HttpStatus.ACCEPTED)
	public Map<String, Integer> sendCampaign(@Valid @RequestBody MarketingCampaignRequest request) {
		int recipientCount = campaignService.sendCampaign(request);
		return Map.of("recipientCount", recipientCount);
	}

}
