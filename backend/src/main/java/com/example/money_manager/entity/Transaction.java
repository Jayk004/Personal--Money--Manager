package com.example.money_manager.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDateTime date;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TransactionType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ledger_id", nullable = false)
    private Ledger ledger;

    public enum TransactionType {
        INCOME, EXPENSE
    }

    public Transaction() {}

    public Transaction(Long id, String description, BigDecimal amount, LocalDateTime date, TransactionType type, Category category, User user, Ledger ledger) {
        this.id = id;
        this.description = description;
        this.amount = amount;
        this.date = date;
        this.type = type;
        this.category = category;
        this.user = user;
        this.ledger = ledger;
    }

    public static TransactionBuilder builder() {
        return new TransactionBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Ledger getLedger() { return ledger; }
    public void setLedger(Ledger ledger) { this.ledger = ledger; }

    public static class TransactionBuilder {
        private Long id;
        private String description;
        private BigDecimal amount;
        private LocalDateTime date;
        private TransactionType type;
        private Category category;
        private User user;
        private Ledger ledger;

        public TransactionBuilder id(Long id) { this.id = id; return this; }
        public TransactionBuilder description(String description) { this.description = description; return this; }
        public TransactionBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public TransactionBuilder date(LocalDateTime date) { this.date = date; return this; }
        public TransactionBuilder type(TransactionType type) { this.type = type; return this; }
        public TransactionBuilder category(Category category) { this.category = category; return this; }
        public TransactionBuilder user(User user) { this.user = user; return this; }
        public TransactionBuilder ledger(Ledger ledger) { this.ledger = ledger; return this; }
        public Transaction build() { return new Transaction(id, description, amount, date, type, category, user, ledger); }
    }
}
