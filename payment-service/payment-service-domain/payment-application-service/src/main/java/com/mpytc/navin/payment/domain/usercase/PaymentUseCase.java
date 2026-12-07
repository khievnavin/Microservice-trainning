package com.mpytc.navin.payment.domain.usercase;

import com.mpytc.navin.order.domain.valueobject.CreditHistoryId;
import com.mpytc.navin.order.domain.valueobject.OrderId;
import com.mpytc.navin.order.domain.valueobject.TransactionType;
import com.mpytc.navin.payment.domain.dto.CreatePaymentCommand;
import com.mpytc.navin.payment.domain.entity.CreditEntry;
import com.mpytc.navin.payment.domain.entity.CreditHistory;
import com.mpytc.navin.payment.domain.entity.Payment;
import com.mpytc.navin.payment.domain.event.PaymentCancelledEvent;
import com.mpytc.navin.payment.domain.event.PaymentCompletedEvent;
import com.mpytc.navin.payment.domain.event.PaymentEvent;
import com.mpytc.navin.payment.domain.event.PaymentFailedEvent;
import com.mpytc.navin.payment.domain.exception.PaymentDomainException;
import com.mpytc.navin.payment.domain.mapper.PaymentDomainMapper;
import com.mpytc.navin.payment.domain.port.input.message.PaymentCancelledMessagePublisher;
import com.mpytc.navin.payment.domain.port.input.message.PaymentCompletedMessagePublisher;
import com.mpytc.navin.payment.domain.port.input.message.PaymentFailedMessagePublisher;
import com.mpytc.navin.payment.domain.port.input.message.PaymentRequestMessageListener;
import com.mpytc.navin.payment.domain.port.output.repository.CreditEntryRepository;
import com.mpytc.navin.payment.domain.port.output.repository.CreditHistoryRepository;
import com.mpytc.navin.payment.domain.port.output.repository.PaymentRepository;
import com.mpytc.navin.payment.domain.service.PaymentDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentUseCase implements PaymentRequestMessageListener {

    private final PaymentDomainService paymentDomainService;
    private final PaymentDomainMapper paymentDomainMapper;
    private final CreditEntryRepository creditEntryRepository;
    private final CreditHistoryRepository creditHistoryRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentCompletedMessagePublisher paymentCompletedMessagePublisher;
    private final PaymentCancelledMessagePublisher paymentCancelledMessagePublisher;
    private final PaymentFailedMessagePublisher paymentFailedMessagePublisher;

    @Override
    public void completePayment(CreatePaymentCommand createPaymentCommand) {
        log.info("Start completePayment use case with orderId: {}", createPaymentCommand.orderId());

        Payment payment = paymentDomainMapper.createPaymentCommandToPayment(createPaymentCommand);

        CreditEntry creditEntry = creditEntryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit entry not found for customer"));

        List<CreditHistory> creditHistories = findOrCreateCreditHistories(creditEntry);

        creditHistories.forEach(creditHistory -> log.info("Credit {} history: {}",
                creditHistory.getTransactionType(),
                creditHistory.getAmount().getAmount()));

        List<String> failureMessages = new ArrayList<>();
        PaymentEvent paymentEvent = paymentDomainService.validateAndInitiatePayment(payment, creditEntry,
                creditHistories, failureMessages);
        log.info("Payment event: {}", paymentEvent);

        // start saving into database
        paymentRepository.save(payment);
        if (failureMessages.isEmpty()) {
            creditEntryRepository.save(creditEntry);
            creditHistoryRepository.save(creditHistories.getLast());
        }

        // start publishing event into message broker
        publishPaymentEvent(paymentEvent);
    }


    @Override
    public void cancelPayment(CreatePaymentCommand cancelPaymentCommand) {
        log.info("Start cancelPayment use case with orderId: {}", cancelPaymentCommand.orderId());

        Payment payment = paymentRepository.findByOrderId(new OrderId(cancelPaymentCommand.orderId()))
                .orElseThrow(() -> new PaymentDomainException("Payment not found for orderId: " + cancelPaymentCommand.orderId()));

        CreditEntry creditEntry = creditEntryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit entry not found for customer"));

        List<CreditHistory> creditHistories = findOrCreateCreditHistories(creditEntry);

        List<String> failureMessages = new ArrayList<>();

        PaymentEvent paymentEvent = paymentDomainService.validateAndCancelPayment(payment, creditEntry, creditHistories, failureMessages);
        log.info("Payment event: {}", paymentEvent);

        // start saving into database
        paymentRepository.save(payment);
        if (failureMessages.isEmpty()) {
            creditEntryRepository.save(creditEntry);
            creditHistoryRepository.save(creditHistories.getLast());
        }

        // start publishing event into message broker
        publishPaymentEvent(paymentEvent);
    }

    /**
     * Load the customer's credit history. If none exists yet (e.g. credit_entries was
     * inserted manually), create an opening CREDIT entry equal to the current balance,
     * so that "total credit - total debit == credit entry amount" holds.
     */
    private List<CreditHistory> findOrCreateCreditHistories(CreditEntry creditEntry) {
        return creditHistoryRepository.findByCustomerId(creditEntry.getCustomerId())
                .orElseGet(() -> {
                    log.info("No credit history for customer {}, creating opening CREDIT of {}",
                            creditEntry.getCustomerId().value(), creditEntry.getTotalCreditAmount().getAmount());
                    CreditHistory opening = creditHistoryRepository.save(CreditHistory.builder()
                            .creditHistoryId(new CreditHistoryId(UUID.randomUUID()))
                            .customerId(creditEntry.getCustomerId())
                            .amount(creditEntry.getTotalCreditAmount())
                            .transactionType(TransactionType.CREDIT)
                            .build());
                    return new ArrayList<>(List.of(opening));
                });
    }

    private void publishPaymentEvent(PaymentEvent paymentEvent) {
        switch (paymentEvent) {
            case PaymentCompletedEvent e -> paymentCompletedMessagePublisher.publish(e);
            case PaymentCancelledEvent e -> paymentCancelledMessagePublisher.publish(e);
            case PaymentFailedEvent e -> paymentFailedMessagePublisher.publish(e);
            default -> throw new PaymentDomainException("Unknown payment event: " + paymentEvent.getClass());
        }
    }

}

//@Component
//@Slf4j
//@RequiredArgsConstructor
//public class CreatePaymentUseCase {
//    private final PaymentDomainService paymentDomainService;
//    private final PaymentRepository paymentRepository;
//    private final PaymentDomainMapper paymentDomainMapper;
//    private final CreditEntityRepository creditEntityRepository;
//    private final CreditHistoryRepository creditHistoryRepository;
//
//    public CreatePaymentResult execute(CreatePaymentCommand createPaymentCommand) {
//        log.info("executing CreatePaymentUseCase: {}", createPaymentCommand);
//
//        //1. convert input object by map-struct
//        Payment payment = paymentDomainMapper.createPaymentCommandToPayment(createPaymentCommand);
//
//        //2. load customer credit
//        CreditEntry creditEntry = creditEntityRepository.findByCustomerId(payment.getCustomerId());
//        if (creditEntry == null) {
//            throw new PaymentDomainException("Could not find credit entry for customer: "
//                    + payment.getCustomerId().value());
//        }
//
//        //3. domain logic (validate → initialize → subtract credit → COMPLETED)
//        CreditHistory creditHistory = paymentDomainService.validateAndInitiatePayment(payment, creditEntry);
//
//        //4. save
//        Payment savePayment = paymentRepository.savePayment(payment);
//        if(savePayment == null){
//            throw  new PaymentDomainException("Could not save payment into Database");
//        }
//        creditEntityRepository.save(creditEntry);
//        creditHistoryRepository.save(creditHistory);
//
//        log.info("Payment {} completed for customer {}", savePayment.getId().value(),
//                payment.getCustomerId().value());
//
//        return new CreatePaymentResult(savePayment.getId().value(), savePayment.getPaymentStatus());
//    }
//}
