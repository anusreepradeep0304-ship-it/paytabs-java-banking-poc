package com.example.system2.config;

import com.example.system2.crypto.CryptoService;
import com.example.system2.model.Card;
import com.example.system2.repo.CardRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Demo data. The PINs below exist only in this source file for the demo;
 * the database stores salted SHA-256 hashes and AES-encrypted card numbers.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final CardRepository cards;
    private final CryptoService crypto;

    public DataSeeder(CardRepository cards, CryptoService crypto) {
        this.cards = cards;
        this.crypto = crypto;
    }

    @Override
    public void run(String... args) {
        seed("4111111111111111", "1234", "Customer One", new BigDecimal("5000.00"));
        seed("4222222222222222", "4321", "Customer Two", new BigDecimal("2500.00"));
    }

    private void seed(String cardNumber, String pin, String owner, BigDecimal balance) {
        String salt = crypto.newSalt();
        cards.save(new Card(
                crypto.lookupHash(cardNumber),
                crypto.encrypt(cardNumber),
                CryptoService.mask(cardNumber),
                salt,
                crypto.hashPin(pin, salt),
                balance,
                owner));
    }
}
