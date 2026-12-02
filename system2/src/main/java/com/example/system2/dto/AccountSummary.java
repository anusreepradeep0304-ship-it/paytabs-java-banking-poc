package com.example.system2.dto;

import java.math.BigDecimal;
import java.util.List;

public record AccountSummary(String card, String ownerName, BigDecimal balance, List<TransactionView> transactions) {
}
