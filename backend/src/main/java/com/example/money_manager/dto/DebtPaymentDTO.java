package com.example.money_manager.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DebtPaymentDTO {
    private Long id;
    private Long debtId;
    private BigDecimal amount;
    private LocalDateTime date;
    private String note;

    public DebtPaymentDTO() {}

    public DebtPaymentDTO(Long id, Long debtId, BigDecimal amount, LocalDateTime date, String note) {
        this.id = id;
        this.debtId = debtId;
        this.amount = amount;
        this.date = date;
        this.note = note;
    }

    public static DebtPaymentDTOBuilder builder() {
        return new DebtPaymentDTOBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getDebtId() { return debtId; }
    public void setDebtId(Long debtId) { this.debtId = debtId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public static class DebtPaymentDTOBuilder {
        private Long id;
        private Long debtId;
        private BigDecimal amount;
        private LocalDateTime date;
        private String note;

        public DebtPaymentDTOBuilder id(Long id) { this.id = id; return this; }
        public DebtPaymentDTOBuilder debtId(Long debtId) { this.debtId = debtId; return this; }
        public DebtPaymentDTOBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public DebtPaymentDTOBuilder date(LocalDateTime date) { this.date = date; return this; }
        public DebtPaymentDTOBuilder note(String note) { this.note = note; return this; }
        public DebtPaymentDTO build() { return new DebtPaymentDTO(id, debtId, amount, date, note); }
    }
}
