package com.dhina.roomsplit.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "expense_splits",
    uniqueConstraints = @UniqueConstraint(name = "uk_expense_split_member", columnNames = {"expense_id", "member_id"}))
public class ExpenseSplit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "expense_id", nullable = false)
    private Expense expense;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private GroupMember member;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal shareAmount;

    protected ExpenseSplit() {}
    public ExpenseSplit(Expense expense, GroupMember member, BigDecimal shareAmount) {
        this.expense = expense; this.member = member; this.shareAmount = shareAmount;
    }
    public Long getId() { return id; }
    public Expense getExpense() { return expense; }
    public GroupMember getMember() { return member; }
    public BigDecimal getShareAmount() { return shareAmount; }
}