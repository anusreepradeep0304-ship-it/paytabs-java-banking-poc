package com.example.system1.web;

import com.example.system1.client.System2Client;
import com.example.system1.dto.ProcessResult;
import com.example.system1.dto.TransactionRequest;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    private final System2Client system2;
    private final TransactionController transactionController;

    public DashboardController(
            System2Client system2,
            TransactionController transactionController) {

        this.system2 = system2;
        this.transactionController = transactionController;
    }

    // Landing page
    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    // Login page
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Redirect users according to their assigned role
    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(role ->
                        role.getAuthority().equals("ROLE_ADMIN"));

        return isAdmin
                ? "redirect:/admin/dashboard"
                : "redirect:/customer/dashboard";
    }

    // Customer dashboard
    @GetMapping("/customer/dashboard")
    public String customerDashboard(
            Authentication authentication, Model model) {

        String cardNumber = authentication.getName();

        Map<String, Object> account =
                system2.getAccountSummary(cardNumber);

        model.addAttribute("account", account);
        model.addAttribute("transactions",
                account.get("transactions"));

        return "customer-dashboard";
    }

    // Process customer transactions
    @PostMapping("/customer/transaction")
    public String customerTransaction(
            Authentication authentication,
            @RequestParam String pin,
            @RequestParam BigDecimal amount,
            @RequestParam String type,
            RedirectAttributes redirectAttributes) {

        TransactionRequest request = new TransactionRequest(
                authentication.getName(),
                pin,
                amount,
                type
        );

        ResponseEntity<?> response =
                transactionController.transaction(request);

        Object body = response.getBody();

        if (body instanceof ProcessResult result) {

            if ("SUCCESS".equals(result.status())) {

                redirectAttributes.addFlashAttribute(
                        "success",
                        "Transaction completed successfully.");

            } else {

                redirectAttributes.addFlashAttribute(
                        "error",
                        result.reason() == null
                                ? "Transaction declined."
                                : result.reason());
            }

        } else if (body instanceof Map<?, ?> error) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    String.valueOf(error.get("reason")));

        } else {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Unable to complete the transaction.");
        }

        return "redirect:/customer/dashboard";
    }

    // Super Admin dashboard
    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {

        List<Map<String, Object>> transactions =
                system2.getAllTransactions();

        long total = transactions.size();

        long successful = transactions.stream()
                .filter(t -> "SUCCESS".equals(t.get("status")))
                .count();

        long declined = transactions.stream()
                .filter(t -> "DECLINED".equals(t.get("status")))
                .count();

        BigDecimal totalVolume = transactions.stream()
                .filter(t -> "SUCCESS".equals(t.get("status")))
                .filter(t -> t.get("amount") != null)
                .map(t -> new BigDecimal(
                        t.get("amount").toString()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        double successRate = total == 0
                ? 0
                : successful * 100.0 / total;

        model.addAttribute("transactions", transactions);
        model.addAttribute("totalTransactions", total);
        model.addAttribute("successfulTransactions", successful);
        model.addAttribute("declinedTransactions", declined);
        model.addAttribute("totalVolume", totalVolume);
        model.addAttribute("successRate", successRate);

        return "admin-dashboard";
    }
}