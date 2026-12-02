package com.example.system2.web;

import com.example.system2.dto.AccountRequest;
import com.example.system2.dto.ProcessRequest;
import com.example.system2.dto.TransactionView;
import com.example.system2.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
public class ProcessController {

    private final TransactionService service;

    public ProcessController(TransactionService service) {
        this.service = service;
    }

    /** Validate card + PIN, check balance, process withdraw / topup. */
    @PostMapping("/process")
    public ResponseEntity<?> process(@RequestBody ProcessRequest req) {
        String error = validate(req);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("status", "ERROR", "reason", error));
        }
        return ResponseEntity.ok(service.process(req));
    }

    /** Super Admin view: every transaction, newest first. */
    @GetMapping("/transactions")
    public List<TransactionView> all() {
        return service.allTransactions();
    }

    /**
     * Customer view: balance + that card's transactions. Called by System 1 after
     * the customer has logged in.
     */
    @PostMapping("/account/summary")
    public ResponseEntity<?> summary(@RequestBody AccountRequest req) {
        if (req == null || req.cardNumber() == null || req.cardNumber().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("status", "ERROR", "reason", "card_number is required"));
        }
        return service.summaryFor(req.cardNumber())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(Map.of("status", "ERROR", "reason", "Invalid card")));
    }

    /**
     * Authenticate a customer without initiating a transaction.
     */
    @PostMapping("/auth/customer")
    public ResponseEntity<?> authenticateCustomer(
            @RequestBody Map<String, String> request) {

        String cardNumber = request.get("card_number");
        String pin = request.get("pin");

        if (service.authenticate(cardNumber, pin)) {
            return ResponseEntity.ok(
                    Map.of("authenticated", true));
        }

        return ResponseEntity.status(401).body(
                Map.of("authenticated", false,
                        "reason", "Invalid credentials"));
    }

    private String validate(ProcessRequest r) {
        if (r == null)
            return "Request body is required";
        if (r.cardNumber() == null || r.cardNumber().isBlank())
            return "card_number is required";
        if (r.pin() == null || r.pin().isBlank())
            return "pin is required";
        if (r.amount() == null)
            return "amount is required";
        if (r.type() == null || r.type().isBlank())
            return "type is required";
        if (r.amount().compareTo(BigDecimal.ZERO) <= 0)
            return "amount must be greater than 0";
        String t = r.type().trim().toLowerCase();
        if (!t.equals("withdraw") && !t.equals("topup"))
            return "type must be either 'withdraw' or 'topup'";
        return null;
    }
}
