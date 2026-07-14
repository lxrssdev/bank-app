package com.elara.spring.app.bankapp.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction  {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //id autoincremental
    private Long id;

    @Column(name = "transaction_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private TransactionType transactionType;

    @Column(nullable = false)
    private BigDecimal amount;
    @Column(name="created_at")
    private LocalDateTime createdAt;
    private String description;

    @ManyToOne
    @JoinColumn(name = "origin_account_id", nullable = false)
    private Account originAccount;
    @ManyToOne
    @JoinColumn(name = "destination_account_id", nullable = true)
    private Account destinationAccount;

    public Transaction(TransactionType transactionType, BigDecimal amount, String description, Account originAccount, Account destinationAccount) {
        this.transactionType = transactionType;
        this.amount = amount;
        this.description = description;
        this.originAccount = originAccount;
        this.destinationAccount = destinationAccount;
    }
    public Transaction(TransactionType transactionType, BigDecimal amount, String description, Account originAccount) {
        this.transactionType = transactionType;
        this.amount = amount;
        this.description = description;
        this.originAccount = originAccount;
    }
    public Transaction(){}

    @PrePersist
    private void prePersist(){
        createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Account getOriginAccount() {
        return originAccount;
    }

    public void setOriginAccount(Account originAccount) {
        this.originAccount = originAccount;
    }

    public Account getDestinationAccount() {
        return destinationAccount;
    }

    public void setDestinationAccount(Account destinationAccount) {
        this.destinationAccount = destinationAccount;
    }
}
