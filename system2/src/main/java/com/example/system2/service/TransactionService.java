package com.example.system2.service;

import com.example.system2.crypto.CryptoService;
import com.example.system2.dto.AccountSummary;
import com.example.system2.dto.ProcessRequest;
import com.example.system2.dto.ProcessResponse;
import com.example.system2.dto.TransactionView;
import com.example.system2.model.Card;
import com.example.system2.model.TransactionRecord;
import com.example.system2.repo.CardRepository;
import com.example.system2.repo.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {

    private final CardRepository cards;
    private final TransactionRepository transactions;
    private final CryptoService crypto;

    public TransactionService(CardRepository cards, TransactionRepository transactions, CryptoService crypto) {
        this.cards = cards;
        this.transactions = transactions;
        this.crypto = crypto;
    }

    /**
     * Core banking logic: card exists -> PIN matches -> balance check -> update
     * balance -> log.
     * Declines are also logged (and committed) because we return instead of
     * throwing.
     */
    @Transactional
    public ProcessResponse process(ProcessRequest req) {
        String cardNumber = req.cardNumber().trim();
        String type = req.type().trim().toLowerCase();
        BigDecimal amount = req.amount().setScale(2, RoundingMode.HALF_UP);

        String hash = crypto.lookupHash(cardNumber);
        String masked = CryptoService.mask(cardNumber);

        Optional<Card> found = cards.findForUpdate(hash);
        if (found.isEmpty()) {
            return decline(hash, masked, type, amount, "Invalid card");
        }
        Card card = found.get();

        if (!crypto.pinMatches(req.pin(), card.getPinSalt(), card.getPinHash())) {
            return decline(hash, masked, type, amount, "Invalid PIN");
        }

        if ("withdraw".equals(type)) {
            if (card.getBalance().compareTo(amount) < 0) {
                return decline(hash, masked, type, amount, "Insufficient balance");
            }
            card.setBalance(card.getBalance().subtract(amount));
        } else {
            card.setBalance(card.getBalance().add(amount));
        }
        cards.save(card);

        TransactionRecord record = transactions.save(
                new TransactionRecord(hash, masked, type, amount, "SUCCESS", null, card.getBalance()));
        return ProcessResponse.success(record.getId(), card.getBalance());
    }

    /**
     * Verify customer credentials without modifying the account balance.
     */
    @Transactional(readOnly = true)
    public boolean authenticate(String cardNumber, String pin) {

        if (cardNumber == null || cardNumber.isBlank()
                || pin == null || pin.isBlank()) {
            return false;
        }

        String hash = crypto.lookupHash(cardNumber.trim());

        return cards.findByCardLookupHash(hash)
                .map(card -> crypto.pinMatches(
                        pin,
                        card.getPinSalt(),
                        card.getPinHash()))
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public List<TransactionView> allTransactions() {
        return transactions.findAllByOrderByTimestampDescIdDesc().stream().map(TransactionView::from).toList();
    }

    @Transactional(readOnly = true)
    public Optional<AccountSummary> summaryFor(String cardNumber) {
        String hash = crypto.lookupHash(cardNumber.trim());
        return cards.findByCardLookupHash(hash).map(card -> new AccountSummary(
                card.getMaskedCard(),
                card.getOwnerName(),
                card.getBalance(),
                transactions.findByCardLookupHashOrderByTimestampDescIdDesc(hash).stream()
                        .map(TransactionView::from).toList()));
    }

    private ProcessResponse decline(String hash, String masked, String type, BigDecimal amount, String reason) {
        TransactionRecord record = transactions.save(
                new TransactionRecord(hash, masked, type, amount, "DECLINED", reason, null));
        return ProcessResponse.declined(record.getId(), reason);
    }
}
