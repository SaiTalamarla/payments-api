package com.fintech.payment.service;

import com.fintech.payment.dto.TransactionDto;
import com.fintech.payment.exception.TransactionNotFoundException;
import com.fintech.payment.exception.InvalidTransactionException;
import com.fintech.payment.model.Transaction;
import com.fintech.payment.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;

    @Transactional
    public TransactionDto.Response createTransaction(TransactionDto.CreateRequest request) {
        log.info("Creating transaction: sender={}, receiver={}, amount={}",
                request.getSenderId(), request.getReceiverId(), request.getAmount());

        // Basic business rule: sender and receiver cannot be the same
        if (request.getSenderId().equals(request.getReceiverId())) {
            throw new InvalidTransactionException("Sender and receiver cannot be the same account");
        }

        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .senderId(request.getSenderId())
                .receiverId(request.getReceiverId())
                .type(request.getType())
                .description(request.getDescription())
                .status(Transaction.TransactionStatus.INITIATED)
                .build();

        Transaction saved = transactionRepository.save(transaction);
        log.info("Transaction created with referenceId={}", saved.getReferenceId());
        return TransactionDto.Response.from(saved);
    }

    public TransactionDto.Response getByReferenceId(String referenceId) {
        Transaction transaction = transactionRepository.findByReferenceId(referenceId)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found: " + referenceId));
        return TransactionDto.Response.from(transaction);
    }

    public TransactionDto.Response getById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found: " + id));
        return TransactionDto.Response.from(transaction);
    }

    public List<TransactionDto.Response> getTransactionsByUser(String userId) {
        return transactionRepository.findAllByUserId(userId)
                .stream()
                .map(TransactionDto.Response::from)
                .collect(Collectors.toList());
    }

    public List<TransactionDto.Response> getTransactionsByStatus(Transaction.TransactionStatus status) {
        return transactionRepository.findByStatus(status)
                .stream()
                .map(TransactionDto.Response::from)
                .collect(Collectors.toList());
    }

    public List<TransactionDto.Response> getTransactionsByDateRange(LocalDateTime from, LocalDateTime to) {
        return transactionRepository.findByDateRange(from, to)
                .stream()
                .map(TransactionDto.Response::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public TransactionDto.Response updateStatus(String referenceId, Transaction.TransactionStatus newStatus) {
        Transaction transaction = transactionRepository.findByReferenceId(referenceId)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found: " + referenceId));

        validateStatusTransition(transaction.getStatus(), newStatus);

        transaction.setStatus(newStatus);
        Transaction updated = transactionRepository.save(transaction);
        log.info("Transaction {} status updated to {}", referenceId, newStatus);
        return TransactionDto.Response.from(updated);
    }

    // Basic state machine — only valid transitions allowed
    private void validateStatusTransition(Transaction.TransactionStatus current,
                                          Transaction.TransactionStatus next) {
        boolean valid = switch (current) {
            case INITIATED -> next == Transaction.TransactionStatus.PENDING
                    || next == Transaction.TransactionStatus.FAILED;
            case PENDING -> next == Transaction.TransactionStatus.SUCCESS
                    || next == Transaction.TransactionStatus.FAILED;
            case SUCCESS -> next == Transaction.TransactionStatus.REVERSED;
            case FAILED, REVERSED -> false;
        };

        if (!valid) {
            throw new InvalidTransactionException(
                    String.format("Cannot transition from %s to %s", current, next));
        }
    }
}
