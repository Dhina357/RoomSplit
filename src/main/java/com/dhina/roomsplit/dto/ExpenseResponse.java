package com.dhina.roomsplit.dto;
import com.dhina.roomsplit.entity.SplitType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
public record ExpenseResponse(Long expenseId, String description, BigDecimal amount,
    SplitType splitType, Long paidByMemberId, String paidByName,
    LocalDateTime createdAt, List<ShareResponse> shares) {
    public record ShareResponse(Long memberId, String memberName, BigDecimal amount) {}
}