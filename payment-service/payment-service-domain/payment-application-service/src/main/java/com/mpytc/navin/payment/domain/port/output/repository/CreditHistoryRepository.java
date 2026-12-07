package com.mpytc.navin.payment.domain.port.output.repository;

import com.mpytc.navin.order.domain.valueobject.CustomerId;
import com.mpytc.navin.payment.domain.entity.CreditHistory;

import java.util.List;
import java.util.Optional;

public interface CreditHistoryRepository {
    Optional<List<CreditHistory>> findByCustomerId(CustomerId customerId);

    CreditHistory save(CreditHistory creditHistory);
}
