package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.ContractRights;
import com.ahead.newrelictest.medium.entity.RightsType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContractRightsRepository extends JpaRepository<ContractRights, Long> {
	List<ContractRights> findByContractId(Long contractId);
	Optional<ContractRights> findByContractIdAndRightsType(Long contractId, RightsType rightsType);
}
