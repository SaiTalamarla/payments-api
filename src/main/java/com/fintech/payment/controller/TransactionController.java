package com.fintech.payment.controller;

import com.fintech.payment.dto.TransactionDto;
import com.fintech.payment.model.Transaction;
import com.fintech.payment.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    // POST /api/v1/transactions
    @PostMapping
    public ResponseEntity<TransactionDto.Response> createTransaction(
            @Valid @RequestBody TransactionDto.CreateRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(transactionService.createTransaction(request));
    }

    // GET /api/v1/transactions/{id}
    @GetMapping("/{id}")
    public ResponseEntity<TransactionDto.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getById(id));
    }

    // GET /api/v1/transactions/ref/{referenceId}
    @GetMapping("/ref/{referenceId}")
    public ResponseEntity<TransactionDto.Response> getByReferenceId(
            @PathVariable String referenceId) {
        return ResponseEntity.ok(transactionService.getByReferenceId(referenceId));
    }

    // GET /api/v1/transactions/user/{userId}
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TransactionDto.Response>> getByUser(@PathVariable String userId) {
        return ResponseEntity.ok(transactionService.getTransactionsByUser(userId));
    }

    // GET /api/v1/transactions?status=PENDING
    @GetMapping
    public ResponseEntity<List<TransactionDto.Response>> getByStatus(
            @RequestParam(required = false) Transaction.TransactionStatus status) {
        return ResponseEntity.ok(transactionService.getTransactionsByStatus(status));
    }

    // GET /api/v1/transactions/range?from=...&to=...
    @GetMapping("/range")
    public ResponseEntity<List<TransactionDto.Response>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(transactionService.getTransactionsByDateRange(from, to));
    }

    // PATCH /api/v1/transactions/{referenceId}/status
    @PatchMapping("/{referenceId}/status")
    public ResponseEntity<TransactionDto.Response> updateStatus(
            @PathVariable String referenceId,
            @Valid @RequestBody TransactionDto.StatusUpdateRequest request) {
        return ResponseEntity.ok(transactionService.updateStatus(referenceId, request.getStatus()));
    }
}
