package com.fintech.payment.dto;

import com.fintech.payment.model.Transaction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be positive")
        private BigDecimal amount;

        @NotBlank(message = "Currency is required")
        private String currency;

        @NotBlank(message = "Sender ID is required")
        private String senderId;

        @NotBlank(message = "Receiver ID is required")
        private String receiverId;

        @NotNull(message = "Transaction type is required")
        private Transaction.TransactionType type;

        private String description;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String referenceId;
        private BigDecimal amount;
        private String currency;
        private String senderId;
        private String receiverId;
        private Transaction.TransactionStatus status;
        private Transaction.TransactionType type;
        private String description;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static Response from(Transaction t) {
            return Response.builder()
                    .id(t.getId())
                    .referenceId(t.getReferenceId())
                    .amount(t.getAmount())
                    .currency(t.getCurrency())
                    .senderId(t.getSenderId())
                    .receiverId(t.getReceiverId())
                    .status(t.getStatus())
                    .type(t.getType())
                    .description(t.getDescription())
                    .createdAt(t.getCreatedAt())
                    .updatedAt(t.getUpdatedAt())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusUpdateRequest {
        @NotNull(message = "Status is required")
        private Transaction.TransactionStatus status;
    }
}
