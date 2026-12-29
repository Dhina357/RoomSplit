package com.dhina.roomsplit.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "expense_groups")
public class ExpenseGroup {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String name;
    @Column(nullable = false, unique = true, length = 12)
    private String inviteCode;
    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected ExpenseGroup() {}
    public ExpenseGroup(String name, String inviteCode) {
        this.name = name;
        this.inviteCode = inviteCode;
        this.createdAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getInviteCode() { return inviteCode; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}