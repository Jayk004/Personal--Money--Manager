package com.example.money_manager.dto;

import com.example.money_manager.entity.Transaction.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionDTO {
    private Long id;
    private String description;
    private BigDecimal amount;
    private LocalDateTime date;
    private TransactionType type;
    private Long categoryId;
    private String categoryName;
    private Long ledgerId;

    public TransactionDTO() {}

    public TransactionDTO(Long id, String description, BigDecimal amount, LocalDateTime date, TransactionType type, Long categoryId, String categoryName, Long ledgerId) {
        this.id = id;
        this.description = description;
        this.amount = amount;
        this.date = date;
        this.type = type;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.ledgerId = ledgerId;
    }

    public static TransactionDTOBuilder builder() {
        return new TransactionDTOBuilder();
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
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public Long getLedgerId() { return ledgerId; }
    public void setLedgerId(Long ledgerId) { this.ledgerId = ledgerId; }

    public static class TransactionDTOBuilder {
        private Long id;
        private String description;
        private BigDecimal amount;
        private LocalDateTime date;
        private TransactionType type;
        private Long categoryId;
        private String categoryName;
        private Long ledgerId;

        public TransactionDTOBuilder id(Long id) { this.id = id; return this; }
        public TransactionDTOBuilder description(String description) { this.description = description; return this; }
        public TransactionDTOBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public TransactionDTOBuilder date(LocalDateTime date) { this.date = date; return this; }
        public TransactionDTOBuilder type(TransactionType type) { this.type = type; return this; }
        public TransactionDTOBuilder categoryId(Long categoryId) { this.categoryId = categoryId; return this; }
        public TransactionDTOBuilder categoryName(String categoryName) { this.categoryName = categoryName; return this; }
        public TransactionDTOBuilder ledgerId(Long ledgerId) { this.ledgerId = ledgerId; return this; }
        public TransactionDTO build() { return new TransactionDTO(id, description, amount, date, type, categoryId, categoryName, ledgerId); }
    }
}
