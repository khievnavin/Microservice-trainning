package com.mpytc.navin.payment.persistence.adapter;

import com.mpytc.navin.order.domain.valueobject.CustomerId;
import com.mpytc.navin.payment.domain.entity.CreditHistory;
import com.mpytc.navin.payment.domain.port.output.repository.CreditHistoryRepository;
import com.mpytc.navin.payment.persistence.entity.CreditHistoryEntity;
import com.mpytc.navin.payment.persistence.mapper.CreditHistoryPersistenceMapper;
import com.mpytc.navin.payment.persistence.repository.CreditHistoryJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class CreditHistoryRepositoryAdapter implements CreditHistoryRepository {
    private final CreditHistoryJpaRepository creditHistoryJpaRepository;
    private final CreditHistoryPersistenceMapper creditHistoryPersistenceMapper;

    @Override
    public Optional<List<CreditHistory>> findByCustomerId(CustomerId customerId) {
        List<CreditHistoryEntity> entities = creditHistoryJpaRepository.findByCustomerId(customerId.value());
        if (entities.isEmpty()) {
            return Optional.empty();
        }
        // mutable list: the domain service appends the new history entry to it
        return Optional.of(entities.stream()
                .map(creditHistoryPersistenceMapper::creditHistoryEntityToCreditHistory)
                .collect(Collectors.toCollection(ArrayList::new)));
    }

    @Override
    public CreditHistory save(CreditHistory creditHistory) {
        CreditHistoryEntity creditHistoryEntity =
                creditHistoryPersistenceMapper.creditHistoryToCreditHistoryEntity(creditHistory);
        CreditHistoryEntity savedCreditHistoryEntity = creditHistoryJpaRepository.save(creditHistoryEntity);
        return creditHistoryPersistenceMapper.creditHistoryEntityToCreditHistory(savedCreditHistoryEntity);
    }
}
