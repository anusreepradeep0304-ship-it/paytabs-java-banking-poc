package com.example.system2.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "cards")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** HMAC-SHA256 of the card number - used for lookups. */
    @Column(nullable = false, unique = true, length = 64)
    private String cardLookupHash;

    /** AES-256-GCM encrypted card number (Base64). */
    @Column(nullable = false, length = 512)
    private String encryptedCardNumber;

    @Column(nullable = false, length = 32)
    private String maskedCard;

    @Column(nullable = false, length = 64)
    private String pinSalt;

    /** SHA-256(salt + pin). The plain PIN is never stored. */
    @Column(nullable = false, length = 64)
    private String pinHash;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(nullable = false)
    private String ownerName;

    protected Card() {
    }

    public Card(String cardLookupHash, String encryptedCardNumber, String maskedCard,
                String pinSalt, String pinHash, BigDecimal balance, String ownerName) {
        this.cardLookupHash = cardLookupHash;
        this.encryptedCardNumber = encryptedCardNumber;
        this.maskedCard = maskedCard;
        this.pinSalt = pinSalt;
        this.pinHash = pinHash;
        this.balance = balance;
        this.ownerName = ownerName;
    }

    public Long getId() { return id; }
    public String getCardLookupHash() { return cardLookupHash; }
    public String getEncryptedCardNumber() { return encryptedCardNumber; }
    public String getMaskedCard() { return maskedCard; }
    public String getPinSalt() { return pinSalt; }
    public String getPinHash() { return pinHash; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public String getOwnerName() { return ownerName; }
}
