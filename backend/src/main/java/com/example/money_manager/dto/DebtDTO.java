package com.example.money_manager.dto;

import com.example.money_manager.entity.Debt.RelationshipType;
import com.example.money_manager.entity.Debt.DebtDirection;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DebtDTO {
    private Long id;
    private String lenderName;
    private RelationshipType relationshipType;
    private DebtDirection direction;
    private String description;
    private BigDecimal originalAmount;
    private LocalDateTime createdAt;
    private BigDecimal totalPaid;
    private BigDecimal remainingAmount;

    public DebtDTO() {}

    public DebtDTO(Long id, String lenderName, RelationshipType relationshipType, DebtDirection direction, String description,
                   BigDecimal originalAmount, LocalDateTime createdAt, BigDecimal totalPaid, BigDecimal remainingAmount) {
        this.id = id;
        this.lenderName = lenderName;
        this.relationshipType = relationshipType;
        this.direction = direction;
        this.description = description;
        this.originalAmount = originalAmount;
        this.createdAt = createdAt;
        this.totalPaid = totalPaid;
        this.remainingAmount = remainingAmount;
    }

    public static DebtDTOBuilder builder() {
        return new DebtDTOBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLenderName() { return lenderName; }
    public void setLenderName(String lenderName) { this.lenderName = lenderName; }
    public RelationshipType getRelationshipType() { return relationshipType; }
    public void setRelationshipType(RelationshipType relationshipType) { this.relationshipType = relationshipType; }
    public DebtDirection getDirection() { return direction; }
    public void setDirection(DebtDirection direction) { this.direction = direction; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getOriginalAmount() { return originalAmount; }
    public void setOriginalAmount(BigDecimal originalAmount) { this.originalAmount = originalAmount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public BigDecimal getTotalPaid() { return totalPaid; }
    public void setTotalPaid(BigDecimal totalPaid) { this.totalPaid = totalPaid; }
    public BigDecimal getRemainingAmount() { return remainingAmount; }
    public void setRemainingAmount(BigDecimal remainingAmount) { this.remainingAmount = remainingAmount; }

    public static class DebtDTOBuilder {
        private Long id;
        private String lenderName;
        private RelationshipType relationshipType;
        private DebtDirection direction;
        private String description;
        private BigDecimal originalAmount;
        private LocalDateTime createdAt;
        private BigDecimal totalPaid;
        private BigDecimal remainingAmount;

        public DebtDTOBuilder id(Long id) { this.id = id; return this; }
        public DebtDTOBuilder lenderName(String lenderName) { this.lenderName = lenderName; return this; }
        public DebtDTOBuilder relationshipType(RelationshipType relationshipType) { this.relationshipType = relationshipType; return this; }
        public DebtDTOBuilder direction(DebtDirection direction) { this.direction = direction; return this; }
        public DebtDTOBuilder description(String description) { this.description = description; return this; }
        public DebtDTOBuilder originalAmount(BigDecimal originalAmount) { this.originalAmount = originalAmount; return this; }
        public DebtDTOBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public DebtDTOBuilder totalPaid(BigDecimal totalPaid) { this.totalPaid = totalPaid; return this; }
        public DebtDTOBuilder remainingAmount(BigDecimal remainingAmount) { this.remainingAmount = remainingAmount; return this; }
        public DebtDTO build() { return new DebtDTO(id, lenderName, relationshipType, direction, description, originalAmount, createdAt, totalPaid, remainingAmount); }
    }
}
