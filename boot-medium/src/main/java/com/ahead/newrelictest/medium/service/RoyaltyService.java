package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.RoyaltyCalculationRequest;
import com.ahead.newrelictest.medium.dto.RoyaltyPaymentRequest;
import com.ahead.newrelictest.medium.dto.RoyaltyPaymentResponse;
import com.ahead.newrelictest.medium.dto.RoyaltySummaryResponse;
import com.ahead.newrelictest.medium.entity.Contract;
import com.ahead.newrelictest.medium.entity.RoyaltyPayment;
import com.ahead.newrelictest.medium.exception.ContractNotFoundException;
import com.ahead.newrelictest.medium.repository.ContractRepository;
import com.ahead.newrelictest.medium.repository.RoyaltyPaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class RoyaltyService {

	private final RoyaltyPaymentRepository royaltyPaymentRepository;
	private final ContractRepository contractRepository;

	public RoyaltyService(RoyaltyPaymentRepository royaltyPaymentRepository,
						  ContractRepository contractRepository) {
		this.royaltyPaymentRepository = royaltyPaymentRepository;
		this.contractRepository = contractRepository;
	}

	@Transactional
	public RoyaltyPaymentResponse recordPayment(RoyaltyPaymentRequest request) {
		Contract contract = contractRepository.findById(request.contractId())
				.orElseThrow(() -> new ContractNotFoundException("Contract not found: " + request.contractId()));

		RoyaltyPayment payment = new RoyaltyPayment();
		payment.setContract(contract);
		payment.setPaymentDate(request.paymentDate());
		payment.setPeriodStart(request.periodStart());
		payment.setPeriodEnd(request.periodEnd());
		payment.setUnitsSold(request.unitsSold());
		payment.setGrossRevenue(request.grossRevenue());
		payment.setRoyaltyRate(request.royaltyRate() != null ? request.royaltyRate() : contract.getRoyaltyPercentage());
		payment.setRoyaltyAmount(request.royaltyAmount());
		payment.setAdvanceDeduction(request.advanceDeduction());
		payment.setNetPayment(request.netPayment());
		payment.setCurrency(request.currency());
		payment.setNotes(request.notes());

		RoyaltyPayment saved = royaltyPaymentRepository.save(payment);
		return RoyaltyPaymentResponse.from(saved);
	}

	public List<RoyaltyPaymentResponse> getPaymentsByContract(Long contractId) {
		return royaltyPaymentRepository.findByContractIdOrderByPaymentDateDesc(contractId).stream()
				.map(RoyaltyPaymentResponse::from)
				.collect(Collectors.toList());
	}

	public RoyaltyPaymentResponse getPaymentById(Long id) {
		RoyaltyPayment payment = royaltyPaymentRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Royalty payment not found: " + id));
		return RoyaltyPaymentResponse.from(payment);
	}

	public RoyaltySummaryResponse calculateRoyalty(RoyaltyCalculationRequest request) {
		Contract contract = contractRepository.findById(request.contractId())
				.orElseThrow(() -> new ContractNotFoundException("Contract not found: " + request.contractId()));

		BigDecimal royaltyRate = contract.getRoyaltyPercentage();
		if (royaltyRate == null) {
			royaltyRate = BigDecimal.ZERO;
		}

		BigDecimal royaltyAmount = request.revenue()
				.multiply(royaltyRate)
				.divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

		BigDecimal advanceAmount = contract.getAdvanceAmount() != null ? contract.getAdvanceAmount() : BigDecimal.ZERO;
		BigDecimal advancePaid = contract.getAdvancePaid() != null ? contract.getAdvancePaid() : BigDecimal.ZERO;
		BigDecimal totalPaidOut = royaltyPaymentRepository.sumNetPaymentByContractId(request.contractId());
		BigDecimal remainingAdvance = advanceAmount.subtract(advancePaid).subtract(totalPaidOut);

		BigDecimal advanceDeduction = BigDecimal.ZERO;
		BigDecimal netPayment = royaltyAmount;

		if (remainingAdvance.compareTo(BigDecimal.ZERO) > 0) {
			advanceDeduction = royaltyAmount.min(remainingAdvance);
			netPayment = royaltyAmount.subtract(advanceDeduction);
		}

		return new RoyaltySummaryResponse(
				contract.getId(),
				contract.getContractId(),
				null,
				request.unitsSold(),
				royaltyAmount,
				advanceDeduction,
				netPayment,
				remainingAdvance
		);
	}

	public RoyaltySummaryResponse getRoyaltySummary(Long contractId) {
		Contract contract = contractRepository.findById(contractId)
				.orElseThrow(() -> new ContractNotFoundException("Contract not found: " + contractId));

		List<RoyaltyPayment> payments = royaltyPaymentRepository.findByContractId(contractId);

		int totalPayments = payments.size();
		int totalUnitsSold = payments.stream()
				.mapToInt(RoyaltyPayment::getUnitsSold)
				.sum();

		BigDecimal totalRoyaltyAmount = payments.stream()
				.map(p -> p.getRoyaltyAmount() != null ? p.getRoyaltyAmount() : BigDecimal.ZERO)
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		BigDecimal totalAdvanceDeduction = payments.stream()
				.map(p -> p.getAdvanceDeduction() != null ? p.getAdvanceDeduction() : BigDecimal.ZERO)
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		BigDecimal totalNetPayment = payments.stream()
				.map(p -> p.getNetPayment() != null ? p.getNetPayment() : BigDecimal.ZERO)
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		BigDecimal advanceAmount = contract.getAdvanceAmount() != null ? contract.getAdvanceAmount() : BigDecimal.ZERO;
		BigDecimal remainingAdvance = advanceAmount.subtract(totalAdvanceDeduction);

		return new RoyaltySummaryResponse(
				contract.getId(),
				contract.getContractId(),
				totalPayments,
				totalUnitsSold,
				totalRoyaltyAmount,
				totalAdvanceDeduction,
				totalNetPayment,
				remainingAdvance
		);
	}

	public List<RoyaltyPaymentResponse> getPublisherRoyalties(Long publisherId) {
		List<Contract> contracts = contractRepository.findByPublisherId(publisherId);
		return contracts.stream()
				.flatMap(contract -> royaltyPaymentRepository.findByContractId(contract.getId()).stream())
				.map(RoyaltyPaymentResponse::from)
				.collect(Collectors.toList());
	}
}
