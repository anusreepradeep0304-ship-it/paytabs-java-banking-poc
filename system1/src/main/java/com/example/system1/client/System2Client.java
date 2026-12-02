
package com.example.system1.client;

import com.example.system1.dto.ProcessResult;
import com.example.system1.dto.TransactionRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;
import java.util.Map;

/**
 * Handles secure communication between the gateway
 * and the internal transaction processing system.
 */
@Component
public class System2Client {

    private final RestClient client;

    public System2Client(
            @Value("${system2.base-url}") String baseUrl,
            @Value("${system2.api-key}") String apiKey) {

        this.client = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("X-Internal-Key", apiKey)
                .build();
    }

    // Process withdrawal and top-up transactions
    public ProcessResult process(TransactionRequest request) {
        return client.post()
                .uri("/process")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(ProcessResult.class);
    }

    // Verify customer credentials
    public boolean authenticate(String cardNumber, String pin) {

        if (cardNumber == null || cardNumber.isBlank()
                || pin == null || pin.isBlank()) {
            return false;
        }

        try {
            Map<String, Object> response = client.post()
                    .uri("/auth/customer")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "card_number", cardNumber,
                            "pin", pin))
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {
                    });

            return response != null
                    && Boolean.TRUE.equals(response.get("authenticated"));

        } catch (HttpClientErrorException.Unauthorized e) {
            return false;
        }
    }

    // Retrieve customer account details and transaction history
    public Map<String, Object> getAccountSummary(String cardNumber) {

        return client.post()
                .uri("/account/summary")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("card_number", cardNumber))
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {
                });
    }

    // Retrieve all transactions for the Super Admin dashboard
    public List<Map<String, Object>> getAllTransactions() {

        return client.get()
                .uri("/transactions")
                .retrieve()
                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {
                });
    }
}
