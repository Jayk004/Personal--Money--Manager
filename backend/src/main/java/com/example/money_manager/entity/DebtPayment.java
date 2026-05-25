package com.example.money_manager.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "debt_payments")
public class DebtPayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDateTime date;

    @Column(length = 500)
    private String note;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "debt_id", nullable = false)
    private Debt debt;

    public DebtPayment() {}

    public DebtPayment(Long id, BigDecimal amount, LocalDateTime date, String note, Debt debt) {
        this.id = id;
        this.amount = amount;
        this.date = date;
        this.note = note;
        this.debt = debt;
    }

    public static DebtPaymentBuilder builder() {
        return new DebtPaymentBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public Debt getDebt() { return debt; }
    public void setDebt(Debt debt) { this.debt = debt; }

    public static class DebtPaymentBuilder {
        private Long id;
        private BigDecimal amount;
        private LocalDateTime date;
        private String note;
        private Debt debt;

        public DebtPaymentBuilder id(Long id) { this.id = id; return this; }
        public DebtPaymentBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public DebtPaymentBuilder date(LocalDateTime date) { this.date = date; return this; }
        public DebtPaymentBuilder note(String note) { this.note = note; return this; }
        public DebtPaymentBuilder debt(Debt debt) { this.debt = debt; return this; }
        public DebtPayment build() { return new DebtPayment(id, amount, date, note, debt); }
    }
}
