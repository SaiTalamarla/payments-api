package com.fintech.payment;

import com.fintech.payment.model.Transaction;
import com.fintech.payment.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final TransactionRepository transactionRepository;

    @Override
    public void run(String... args) {
        log.info("Loading sample transaction data...");

        transactionRepository.save(Transaction.builder()
                .referenceId("TXN-UPI-001")
                .amount(new BigDecimal("1500.00"))
                .currency("INR")
                .senderId("user@okaxis")
                .receiverId("merchant@oksbi")
                .type(Transaction.TransactionType.UPI)
                .status(Transaction.TransactionStatus.SUCCESS)
                .description("Payment for groceries")
                .build());

        transactionRepository.save(Transaction.builder()
                .referenceId("TXN-IMPS-002")
                .amount(new BigDecimal("50000.00"))
                .currency("INR")
                .senderId("9876543210@ybl")
                .receiverId("1234567890@hdfc")
                .type(Transaction.TransactionType.IMPS)
                .status(Transaction.TransactionStatus.PENDING)
                .description("Rent payment")
                .build());

        transactionRepository.save(Transaction.builder()
                .referenceId("TXN-UPI-003")
                .amount(new BigDecimal("250.00"))
                .currency("INR")
                .senderId("user@okaxis")
                .receiverId("restaurant@paytm")
                .type(Transaction.TransactionType.UPI)
                .status(Transaction.TransactionStatus.FAILED)
                .description("Food order")
                .build());

        log.info("Sample data loaded. 3 transactions created.");
        log.info("H2 Console available at: http://localhost:8080/h2-console");
        log.info("JDBC URL: jdbc:h2:mem:paymentdb");
    }
}
