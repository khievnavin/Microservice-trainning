package com.mpytc.navin.order.domain.port.repository;

import com.mpytc.navin.order.domain.entity.Business;

import java.util.Optional;

public interface BusinessRepository {

    Optional<Business> findBusiness(Business business);
}
