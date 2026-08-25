package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.ContractRequest;
import com.ahead.newrelictest.medium.dto.ContractResponse;
import com.ahead.newrelictest.medium.dto.ContractRightsRequest;
import com.ahead.newrelictest.medium.dto.ContractRightsResponse;
import com.ahead.newrelictest.medium.dto.ContractSummaryResponse;
import com.ahead.newrelictest.medium.dto.UpdateContractRequest;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.entity.Contract;
import com.ahead.newrelictest.medium.entity.ContractRights;
import com.ahead.newrelictest.medium.entity.ContractStatus;
import com.ahead.newrelictest.medium.entity.Publisher;
import com.ahead.newrelictest.medium.exception.ContractNotFoundException;
import com.ahead.newrelictest.medium.exception.InvalidContractException;
import com.ahead.newrelictest.medium.exception.PublisherNotFoundException;
import com.ahead.newrelictest.medium.repository.BookRepository;
import com.ahead.newrelictest.medium.repository.ContractRepository;
import com.ahead.newrelictest.medium.repository.ContractRightsRepository;
import com.ahead.newrelictest.medium.repository.PublisherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class ContractService {

	private final ContractRepository contractRepository;
	private final ContractRightsRepository contractRightsRepository;
	private final PublisherRepository publisherRepository;
	private final BookRepository bookRepository;

	public ContractService(ContractRepository contractRepository,
						   ContractRightsRepository contractRightsRepository,
						   PublisherRepository publisherRepository,
						   BookRepository bookRepository) {
		this.contractRepository = contractRepository;
		this.contractRightsRepository = contractRightsRepository;
		this.publisherRepository = publisherRepository;
		this.bookRepository = bookRepository;
	}

	public List<ContractResponse> findAll() {
		return contractRepository.findAll().stream()
				.map(contract -> {
					List<ContractRightsResponse> rights = getRightsByContractId(contract.getId());
					return ContractResponse.from(contract, rights);
				})
				.collect(Collectors.toList());
	}

	public ContractResponse findById(Long id) {
		Contract contract = contractRepository.findById(id)
				.orElseThrow(() -> new ContractNotFoundException("Contract not found: " + id));
		List<ContractRightsResponse> rights = getRightsByContractId(id);
		return ContractResponse.from(contract, rights);
	}

	public ContractResponse findByContractId(String contractId) {
		Contract contract = contractRepository.findByContractId(contractId)
				.orElseThrow(() -> new ContractNotFoundException("Contract not found: " + contractId));
		List<ContractRightsResponse> rights = getRightsByContractId(contract.getId());
		return ContractResponse.from(contract, rights);
	}

	public List<ContractSummaryResponse> findByPublisher(Long publisherId) {
		return contractRepository.findByPublisherId(publisherId).stream()
				.map(ContractSummaryResponse::from)
				.collect(Collectors.toList());
	}

	public List<ContractSummaryResponse> findByBook(Long bookId) {
		return contractRepository.findByBookId(bookId).stream()
				.map(ContractSummaryResponse::from)
				.collect(Collectors.toList());
	}

	@Transactional
	public ContractResponse create(ContractRequest request) {
		Publisher publisher = publisherRepository.findById(request.publisherId())
				.orElseThrow(() -> new PublisherNotFoundException("Publisher not found: " + request.publisherId()));

		Book book = bookRepository.findById(request.bookId())
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + request.bookId()));

		if (request.endDate() != null && request.endDate().isBefore(request.startDate())) {
			throw new InvalidContractException("End date cannot be before start date");
		}

		Contract contract = new Contract();
		contract.setPublisher(publisher);
		contract.setBook(book);
		contract.setStartDate(request.startDate());
		contract.setEndDate(request.endDate());
		contract.setRoyaltyPercentage(request.royaltyPercentage());
		contract.setAdvanceAmount(request.advanceAmount());
		contract.setMinimumPrintRun(request.minimumPrintRun());
		contract.setTerritory(request.territory());
		contract.setSpecificTerritories(request.specificTerritories());
		contract.setExclusiveRights(request.exclusiveRights());
		contract.setAutoRenewal(request.autoRenewal());
		contract.setNotes(request.notes());

		Contract saved = contractRepository.save(contract);
		return ContractResponse.from(saved, List.of());
	}

	@Transactional
	public ContractResponse update(Long id, UpdateContractRequest request) {
		Contract contract = contractRepository.findById(id)
				.orElseThrow(() -> new ContractNotFoundException("Contract not found: " + id));

		if (request.status() != null) {
			contract.setStatus(request.status());
		}
		if (request.startDate() != null) {
			contract.setStartDate(request.startDate());
		}
		if (request.endDate() != null) {
			if (contract.getStartDate() != null && request.endDate().isBefore(contract.getStartDate())) {
				throw new InvalidContractException("End date cannot be before start date");
			}
			contract.setEndDate(request.endDate());
		}
		if (request.royaltyPercentage() != null) {
			contract.setRoyaltyPercentage(request.royaltyPercentage());
		}
		if (request.advanceAmount() != null) {
			contract.setAdvanceAmount(request.advanceAmount());
		}
		if (request.advancePaid() != null) {
			contract.setAdvancePaid(request.advancePaid());
		}
		if (request.minimumPrintRun() != null) {
			contract.setMinimumPrintRun(request.minimumPrintRun());
		}
		if (request.territory() != null) {
			contract.setTerritory(request.territory());
		}
		if (request.specificTerritories() != null) {
			contract.setSpecificTerritories(request.specificTerritories());
		}
		if (request.exclusiveRights() != null) {
			contract.setExclusiveRights(request.exclusiveRights());
		}
		if (request.autoRenewal() != null) {
			contract.setAutoRenewal(request.autoRenewal());
		}
		if (request.notes() != null) {
			contract.setNotes(request.notes());
		}

		Contract updated = contractRepository.save(contract);
		List<ContractRightsResponse> rights = getRightsByContractId(id);
		return ContractResponse.from(updated, rights);
	}

	@Transactional
	public void updateStatus(Long id, ContractStatus status) {
		Contract contract = contractRepository.findById(id)
				.orElseThrow(() -> new ContractNotFoundException("Contract not found: " + id));
		contract.setStatus(status);
		contractRepository.save(contract);
	}

	@Transactional
	public ContractRightsResponse addRights(Long contractId, ContractRightsRequest request) {
		Contract contract = contractRepository.findById(contractId)
				.orElseThrow(() -> new ContractNotFoundException("Contract not found: " + contractId));

		ContractRights rights = new ContractRights();
		rights.setContract(contract);
		rights.setRightsType(request.rightsType());
		rights.setGranted(request.granted());
		rights.setStartDate(request.startDate());
		rights.setEndDate(request.endDate());
		rights.setNotes(request.notes());

		ContractRights saved = contractRightsRepository.save(rights);
		return ContractRightsResponse.from(saved);
	}

	@Transactional
	public void removeRights(Long contractId, Long rightsId) {
		ContractRights rights = contractRightsRepository.findById(rightsId)
				.orElseThrow(() -> new NoSuchElementException("Contract rights not found: " + rightsId));

		if (!rights.getContract().getId().equals(contractId)) {
			throw new InvalidContractException("Rights do not belong to this contract");
		}

		contractRightsRepository.delete(rights);
	}

	public List<ContractSummaryResponse> getActiveContracts(Long publisherId) {
		return contractRepository.findByPublisherIdAndStatus(publisherId, ContractStatus.ACTIVE).stream()
				.map(ContractSummaryResponse::from)
				.collect(Collectors.toList());
	}

	public List<ContractSummaryResponse> checkExpiring(int daysAhead) {
		LocalDate futureDate = LocalDate.now().plusDays(daysAhead);
		return contractRepository.findAll().stream()
				.filter(contract -> contract.getEndDate() != null &&
						contract.getEndDate().isAfter(LocalDate.now()) &&
						contract.getEndDate().isBefore(futureDate) &&
						contract.getStatus() == ContractStatus.ACTIVE)
				.map(ContractSummaryResponse::from)
				.collect(Collectors.toList());
	}

	private List<ContractRightsResponse> getRightsByContractId(Long contractId) {
		return contractRightsRepository.findByContractId(contractId).stream()
				.map(ContractRightsResponse::from)
				.collect(Collectors.toList());
	}
}
