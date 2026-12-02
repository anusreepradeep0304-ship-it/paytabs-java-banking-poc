package com.example.system1.web;

import com.example.system1.client.System2Client;
import com.example.system1.dto.ProcessResult;
import com.example.system1.dto.TransactionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.Map;

@RestController
public class TransactionController {

    private static final Logger log = LoggerFactory.getLogger(TransactionController.class);

    private final System2Client system2;

    public TransactionController(System2Client system2) {
        this.system2 = system2;
    }

    /**
     * System 1: validate -> route by card range -> forward to System 2.
     *   400 = bad input, 422 = declined, 200 = success, 503 = System 2 unreachable.
     */
    @PostMapping("/transaction")
    public ResponseEntity<?> transaction(@RequestBody(required = false) TransactionRequest req) {

        // 1. Basic validation
        String error = validate(req);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("status", "ERROR", "reason", error));
        }

        // 2. Routing: only card numbers starting with '4' (simulated Visa range) go to System 2
        String card = req.cardNumber().trim();
        if (!card.startsWith("4")) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(Map.of("status", "DECLINED", "reason", "Card range not supported"));
        }

        // 3. Forward a normalised copy to System 2
        TransactionRequest normalised = new TransactionRequest(
                card, req.pin(), req.amount(), req.type().trim().toLowerCase());
        try {
            ProcessResult result = system2.process(normalised);
            if (result == null) {
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                        .body(Map.of("status", "ERROR", "reason", "Empty response from processing system"));
            }
            HttpStatus status = "SUCCESS".equals(result.status()) ? HttpStatus.OK : HttpStatus.UNPROCESSABLE_ENTITY;
            return ResponseEntity.status(status).body(result);
        } catch (RestClientException e) {
            // Log only the exception type - never the request (it contains the PIN)
            log.error("Call to System 2 failed: {}", e.getClass().getSimpleName());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("status", "ERROR", "reason", "Processing system unavailable"));
        }
    }

    private String validate(TransactionRequest r) {
        if (r == null) return "Request body is required";
        if (r.cardNumber() == null || r.cardNumber().isBlank()) return "card_number is required";
        if (r.pin() == null || r.pin().isBlank()) return "pin is required";
        if (r.amount() == null) return "amount is required";
        if (r.type() == null || r.type().isBlank()) return "type is required";
        if (r.amount().compareTo(BigDecimal.ZERO) <= 0) return "amount must be greater than 0";
        if (r.amount().stripTrailingZeros().scale() > 2) return "amount can have at most 2 decimal places";
        String t = r.type().trim().toLowerCase();
        if (!t.equals("withdraw") && !t.equals("topup")) return "type must be either 'withdraw' or 'topup'";
        if (!r.cardNumber().trim().matches("\\d{12,19}")) return "card_number must be 12 to 19 digits";
        return null;
    }
}
