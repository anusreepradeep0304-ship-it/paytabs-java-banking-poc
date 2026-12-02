package com.example.system2.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AccountRequest(@JsonProperty("card_number") String cardNumber) {

    @Override
    public String toString() {
        return "AccountRequest[card=****]";
    }
}
