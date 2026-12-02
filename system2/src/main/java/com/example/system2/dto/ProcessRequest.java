package com.example.system2.dto;

import com.example.system2.crypto.CryptoService;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record ProcessRequest(
        @JsonProperty("card_number") String cardNumber,
        @JsonProperty("pin") String pin,
        @JsonProperty("amount") BigDecimal amount,
        @JsonProperty("type") String type) {

    /** Overridden so the PIN and full card number can never end up in a log line. */
    @Override
    public String toString() {
        return "ProcessRequest[card=" + CryptoService.mask(cardNumber == null ? null : cardNumber.trim())
                + ", type=" + type + ", amount=" + amount + ", pin=****]";
    }
}
