package com.example.system2.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProcessResponse(String status, String reason, BigDecimal balance, Long transactionId) {

    public static ProcessResponse success(Long transactionId, BigDecimal balance) {
        return new ProcessResponse("SUCCESS", null, balance, transactionId);
    }

    public static ProcessResponse declined(Long transactionId, String reason) {
        return new ProcessResponse("DECLINED", reason, null, transactionId);
    }
}
