package com.example.money_manager.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "debts")
public class Debt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String lenderName;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private RelationshipType relationshipType;

    @Column
    @Enumerated(EnumType.STRING)
    private DebtDirection direction;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal originalAmount;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "debt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DebtPayment> payments = new ArrayList<>();

    public enum RelationshipType {
        FATHER, MOTHER, RELATIVE, FRIEND, LOAN, OTHER
    }

    public enum DebtDirection {
        BORROWED, LENT
    }

    public Debt() {}

    public Debt(Long id, String lenderName, RelationshipType relationshipType, DebtDirection direction, String description, BigDecimal originalAmount, LocalDateTime createdAt, User user) {
        this.id = id;
        this.lenderName = lenderName;
        this.relationshipType = relationshipType;
        this.direction = direction;
        this.description = description;
        this.originalAmount = originalAmount;
        this.createdAt = createdAt;
        this.user = user;
    }

    public static DebtBuilder builder() {
        return new DebtBuilder();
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
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public List<DebtPayment> getPayments() { return payments; }
    public void setPayments(List<DebtPayment> payments) { this.payments = payments; }

    public static class DebtBuilder {
        private Long id;
        private String lenderName;
        private RelationshipType relationshipType;
        private DebtDirection direction;
        private String description;
        private BigDecimal originalAmount;
        private LocalDateTime createdAt;
        private User user;

        public DebtBuilder id(Long id) { this.id = id; return this; }
        public DebtBuilder lenderName(String lenderName) { this.lenderName = lenderName; return this; }
        public DebtBuilder relationshipType(RelationshipType relationshipType) { this.relationshipType = relationshipType; return this; }
        public DebtBuilder direction(DebtDirection direction) { this.direction = direction; return this; }
        public DebtBuilder description(String description) { this.description = description; return this; }
        public DebtBuilder originalAmount(BigDecimal originalAmount) { this.originalAmount = originalAmount; return this; }
        public DebtBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public DebtBuilder user(User user) { this.user = user; return this; }
        public Debt build() { return new Debt(id, lenderName, relationshipType, direction, description, originalAmount, createdAt, user); }
    }
}
