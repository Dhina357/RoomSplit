package com.dhina.roomsplit.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "group_members",
    uniqueConstraints = @UniqueConstraint(name = "uk_group_member_email", columnNames = {"group_id", "email"}))
public class GroupMember {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    private ExpenseGroup group;
    @Column(nullable = false, length = 80)
    private String name;
    @Column(nullable = false, length = 150)
    private String email;
    @Column(nullable = false)
    private LocalDateTime joinedAt;

    protected GroupMember() {}
    public GroupMember(ExpenseGroup group, String name, String email) {
        this.group = group;
        this.name = name;
        this.email = email;
        this.joinedAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public ExpenseGroup getGroup() { return group; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
}