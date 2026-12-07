package com.mpytc.navin.payment.domain.service;

import com.mpytc.navin.payment.domain.entity.CreditEntry;
import com.mpytc.navin.payment.domain.entity.CreditHistory;
import com.mpytc.navin.payment.domain.entity.Payment;
import com.mpytc.navin.payment.domain.event.PaymentEvent;

import java.util.List;

public interface PaymentDomainService {
    PaymentEvent validateAndInitiatePayment(Payment payment,
                                            CreditEntry creditEntry,
                                            List<CreditHistory> creditHistories,
                                            List<String> failureMessages);

    PaymentEvent validateAndCancelPayment(Payment payment,
                                          CreditEntry creditEntry,
                                          List<CreditHistory> creditHistories,
                                          List<String> failureMessages);
}
