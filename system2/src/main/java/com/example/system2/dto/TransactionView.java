package com.example.system2.dto;

import com.example.system2.model.TransactionRecord;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionView(Long id, String card, String type, BigDecimal amount, String status,
                              String reason, BigDecimal balanceAfter, Instant timestamp) {

    public static TransactionView from(TransactionRecord t) {
        return new TransactionView(t.getId(), t.getMaskedCard(), t.getType(), t.getAmount(), t.getStatus(),
                t.getReason(), t.getBalanceAfter(), t.getTimestamp());
    }
}
