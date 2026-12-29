package com.dhina.roomsplit.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "expenses")
public class Expense {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    private ExpenseGroup group;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paid_by_member_id", nullable = false)
    private GroupMember paidBy;
    @Column(nullable = false, length = 150)
    private String description;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private SplitType splitType;
    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected Expense() {}
    public Expense(ExpenseGroup group, GroupMember paidBy, String description,
                   BigDecimal amount, SplitType splitType) {
        this.group = group; this.paidBy = paidBy; this.description = description;
        this.amount = amount; this.splitType = splitType; this.createdAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public ExpenseGroup getGroup() { return group; }
    public GroupMember getPaidBy() { return paidBy; }
    public String getDescription() { return description; }
    public BigDecimal getAmount() { return amount; }
    public SplitType getSplitType() { return splitType; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}