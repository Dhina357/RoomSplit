package com.dhina.roomsplit.dto;
import com.dhina.roomsplit.entity.SplitType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
public record CreateExpenseRequest(
    @NotNull Long paidByMemberId,
    @NotBlank @Size(max=150) String description,
    @NotNull @DecimalMin("0.01") @Digits(integer=10, fraction=2) BigDecimal amount,
    @NotNull SplitType splitType,
    List<@NotNull Long> participantIds,
    List<@Valid CustomShareRequest> customShares
) {}