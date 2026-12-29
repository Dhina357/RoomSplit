package com.dhina.roomsplit.dto;
import java.math.BigDecimal;
public record BalanceResponse(Long memberId, String memberName,
    BigDecimal paid, BigDecimal owed, BigDecimal netBalance) {}