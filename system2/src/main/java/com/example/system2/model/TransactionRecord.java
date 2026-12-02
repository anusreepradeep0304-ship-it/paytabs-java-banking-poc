package com.example.system2.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/** One row per transaction attempt (successful or declined). Only the masked card number is kept. */
@Entity
@Table(name = "bank_transactions")
public class TransactionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String cardLookupHash;

    @Column(nullable = false, length = 32)
    private String maskedCard;

    @Column(nullable = false, length = 16)
    private String type;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 16)
    private String status;

    @Column(length = 100)
    private String reason;

    @Column(precision = 19, scale = 2)
    private BigDecimal balanceAfter;

    @Column(nullable = false)
    private Instant timestamp;

    protected TransactionRecord() {
    }

    public TransactionRecord(String cardLookupHash, String maskedCard, String type, BigDecimal amount,
                             String status, String reason, BigDecimal balanceAfter) {
        this.cardLookupHash = cardLookupHash;
        this.maskedCard = maskedCard;
        this.type = type;
        this.amount = amount;
        this.status = status;
        this.reason = reason;
        this.balanceAfter = balanceAfter;
        this.timestamp = Instant.now();
    }

    public Long getId() { return id; }
    public String getCardLookupHash() { return cardLookupHash; }
    public String getMaskedCard() { return maskedCard; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getReason() { return reason; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public Instant getTimestamp() { return timestamp; }
}
