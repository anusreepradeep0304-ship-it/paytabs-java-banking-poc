package com.example.system1.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record TransactionRequest(
        @JsonProperty("card_number") String cardNumber,
        @JsonProperty("pin") String pin,
        @JsonProperty("amount") BigDecimal amount,
        @JsonProperty("type") String type) {

    /** Overridden so the PIN and full card number can never end up in a log line. */
    @Override
    public String toString() {
        String masked = (cardNumber == null || cardNumber.length() < 9)
                ? "****"
                : cardNumber.substring(0, 4) + "****" + cardNumber.substring(cardNumber.length() - 4);
        return "TransactionRequest[card=" + masked + ", type=" + type + ", amount=" + amount + ", pin=****]";
    }
}
