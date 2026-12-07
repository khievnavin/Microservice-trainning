package com.mpytc.navin.payment.persistence.mapper;

import com.mpytc.navin.payment.domain.entity.CreditEntry;
import com.mpytc.navin.payment.persistence.entity.CreditEntryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CreditEntryPersistenceMapper {
    @Mapping(source = "id.value", target = "id")
    @Mapping(source = "customerId.value", target = "customerId")
    @Mapping(source = "totalCreditAmount.amount", target = "totalCreditAmount")
    CreditEntryEntity creditEntryToCreditEntryEntity(CreditEntry creditEntry);

    @Mapping(target = "creditEntryId.value", source = "id")
    @Mapping(target = "customerId.value", source = "customerId")
    @Mapping(target = "totalCreditAmount.amount", source = "totalCreditAmount")
    CreditEntry creditEntryEntityToCreditEntry(CreditEntryEntity creditEntryEntity);
}
