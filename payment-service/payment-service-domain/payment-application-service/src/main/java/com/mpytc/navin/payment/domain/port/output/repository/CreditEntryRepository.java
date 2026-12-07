package com.mpytc.navin.payment.domain.port.output.repository;

import com.mpytc.navin.order.domain.valueobject.CustomerId;
import com.mpytc.navin.payment.domain.entity.CreditEntry;

import java.util.Optional;

public interface CreditEntryRepository {
    Optional<CreditEntry> findByCustomerId(CustomerId customerId);

    CreditEntry save(CreditEntry creditEntry);
}
