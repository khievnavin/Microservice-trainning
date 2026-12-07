package com.mpytc.navin.payment.persistence.adapter;

import com.mpytc.navin.order.domain.valueobject.OrderId;
import com.mpytc.navin.payment.domain.entity.Payment;
import com.mpytc.navin.payment.domain.port.output.repository.PaymentRepository;
import com.mpytc.navin.payment.persistence.entity.PaymentEntity;
import com.mpytc.navin.payment.persistence.mapper.PaymentPersistenceMapper;
import com.mpytc.navin.payment.persistence.repository.PaymentJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PaymentRepositoryAdapter implements PaymentRepository {
    private final PaymentJpaRepository paymentJpaRepository;
    private final PaymentPersistenceMapper paymentPersistenceMapper;

    @Override
    public Optional<Payment> findByOrderId(OrderId orderId) {
        return paymentJpaRepository.findByOrderId(orderId.value())
                .map(paymentPersistenceMapper::paymentEntityToPayment);
    }

    @Override
    public Payment save(Payment payment) {
        PaymentEntity paymentEntity = paymentPersistenceMapper.paymentToPaymentEntity(payment);
        PaymentEntity savedPaymentEntity = paymentJpaRepository.save(paymentEntity);
        return paymentPersistenceMapper.paymentEntityToPayment(savedPaymentEntity);
    }
}
