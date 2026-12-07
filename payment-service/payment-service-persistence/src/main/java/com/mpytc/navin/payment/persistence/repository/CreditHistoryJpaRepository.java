package com.mpytc.navin.payment.persistence.repository;

import com.mpytc.navin.payment.persistence.entity.CreditHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CreditHistoryJpaRepository extends JpaRepository<CreditHistoryEntity, UUID> {
    List<CreditHistoryEntity> findByCustomerId(UUID customerId);
}
