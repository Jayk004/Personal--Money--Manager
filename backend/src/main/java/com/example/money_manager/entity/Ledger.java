package com.example.money_manager.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ledgers")
public class Ledger {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public Ledger() {}

    public Ledger(Long id, String name, String description, LocalDateTime createdAt, User user) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.createdAt = createdAt;
        this.user = user;
    }

    public static LedgerBuilder builder() {
        return new LedgerBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public static class LedgerBuilder {
        private Long id;
        private String name;
        private String description;
        private LocalDateTime createdAt;
        private User user;

        public LedgerBuilder id(Long id) { this.id = id; return this; }
        public LedgerBuilder name(String name) { this.name = name; return this; }
        public LedgerBuilder description(String description) { this.description = description; return this; }
        public LedgerBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public LedgerBuilder user(User user) { this.user = user; return this; }
        public Ledger build() { return new Ledger(id, name, description, createdAt, user); }
    }
}
