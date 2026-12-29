package com.dhina.roomsplit.service;

import com.dhina.roomsplit.dto.*;
import com.dhina.roomsplit.entity.*;
import com.dhina.roomsplit.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ExpenseService {
    private final ExpenseGroupRepository groupRepository;
    private final GroupMemberRepository memberRepository;
    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository splitRepository;

    public ExpenseService(ExpenseGroupRepository groupRepository,
                          GroupMemberRepository memberRepository,
                          ExpenseRepository expenseRepository,
                          ExpenseSplitRepository splitRepository) {
        this.groupRepository = groupRepository;
        this.memberRepository = memberRepository;
        this.expenseRepository = expenseRepository;
        this.splitRepository = splitRepository;
    }

    @Transactional
    public ExpenseResponse createExpense(Long groupId, CreateExpenseRequest request) {
        ExpenseGroup group = groupRepository.findById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found"));
        GroupMember payer = memberRepository.findByIdAndGroupId(request.paidByMemberId(), groupId)
            .orElseThrow(() -> new IllegalArgumentException("Payer is not a member of this group"));

        BigDecimal total = request.amount().setScale(2, RoundingMode.UNNECESSARY);
        Map<Long, BigDecimal> shares = calculateShares(request, groupId, total);

        Expense expense = expenseRepository.save(new Expense(group, payer,
            request.description().trim(), total, request.splitType()));

        List<ExpenseSplit> saved = new ArrayList<>();
        for (Map.Entry<Long, BigDecimal> entry : shares.entrySet()) {
            GroupMember member = memberRepository.findByIdAndGroupId(entry.getKey(), groupId)
                .orElseThrow(() -> new IllegalArgumentException("Participant is not in this group"));
            saved.add(splitRepository.save(new ExpenseSplit(expense, member, entry.getValue())));
        }
        return toResponse(expense, saved);
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpenses(Long groupId) {
        ensureGroupExists(groupId);
        List<Expense> expenses = expenseRepository.findAllByGroupIdOrderByCreatedAtDesc(groupId);
        if (expenses.isEmpty()) return List.of();

        List<Long> expenseIds = expenses.stream().map(Expense::getId).toList();
        Map<Long, List<ExpenseSplit>> splitsByExpense = splitRepository
            .findAllByExpenseIdIn(expenseIds).stream()
            .collect(Collectors.groupingBy(s -> s.getExpense().getId()));

        return expenses.stream()
            .map(e -> toResponse(e, splitsByExpense.getOrDefault(e.getId(), List.of())))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BalanceResponse> getBalances(Long groupId) {
        ensureGroupExists(groupId);
        List<GroupMember> members = memberRepository.findAllByGroupId(groupId);
        List<Expense> expenses = expenseRepository.findAllByGroupIdOrderByCreatedAtDesc(groupId);

        Map<Long, BigDecimal> paid = new HashMap<>();
        Map<Long, BigDecimal> owed = new HashMap<>();
        for (GroupMember member : members) {
            paid.put(member.getId(), BigDecimal.ZERO.setScale(2));
            owed.put(member.getId(), BigDecimal.ZERO.setScale(2));
        }

        if (!expenses.isEmpty()) {
            List<Long> expenseIds = expenses.stream().map(Expense::getId).toList();
            for (Expense expense : expenses) {
                paid.merge(expense.getPaidBy().getId(), expense.getAmount(), BigDecimal::add);
            }
            for (ExpenseSplit split : splitRepository.findAllByExpenseIdIn(expenseIds)) {
                owed.merge(split.getMember().getId(), split.getShareAmount(), BigDecimal::add);
            }
        }

        return members.stream().map(member -> {
            BigDecimal memberPaid = paid.get(member.getId());
            BigDecimal memberOwed = owed.get(member.getId());
            return new BalanceResponse(member.getId(), member.getName(), memberPaid,
                memberOwed, memberPaid.subtract(memberOwed));
        }).toList();
    }

    private Map<Long, BigDecimal> calculateShares(CreateExpenseRequest request,
                                                   Long groupId, BigDecimal total) {
        Map<Long, BigDecimal> shares = new LinkedHashMap<>();

        if (request.splitType() == SplitType.EQUAL) {
            if (request.participantIds() == null || request.participantIds().isEmpty()) {
                throw new IllegalArgumentException("Choose at least one participant");
            }
            List<Long> ids = request.participantIds().stream().distinct().toList();
            if (ids.size() != request.participantIds().size()) {
                throw new IllegalArgumentException("Duplicate participants are not allowed");
            }
            ids.forEach(id -> requireMember(id, groupId));

            long cents = total.movePointRight(2).longValueExact();
            long base = cents / ids.size();
            long remainder = cents % ids.size();
            for (int i = 0; i < ids.size(); i++) {
                shares.put(ids.get(i), BigDecimal.valueOf(base + (i < remainder ? 1 : 0), 2));
            }
        } else {
            if (request.customShares() == null || request.customShares().isEmpty()) {
                throw new IllegalArgumentException("Provide custom shares");
            }
            for (CustomShareRequest share : request.customShares()) {
                requireMember(share.memberId(), groupId);
                BigDecimal amount = share.amount().setScale(2, RoundingMode.UNNECESSARY);
                if (amount.signum() <= 0) {
                    throw new IllegalArgumentException("Each share must be greater than zero");
                }
                if (shares.putIfAbsent(share.memberId(), amount) != null) {
                    throw new IllegalArgumentException("Duplicate members in custom shares");
                }
            }
            BigDecimal sum = shares.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (sum.compareTo(total) != 0) {
                throw new IllegalArgumentException("Custom shares must equal the expense total");
            }
        }
        return shares;
    }

    private void requireMember(Long memberId, Long groupId) {
        if (memberRepository.findByIdAndGroupId(memberId, groupId).isEmpty()) {
            throw new IllegalArgumentException("Member " + memberId + " does not belong to this group");
        }
    }

    private void ensureGroupExists(Long groupId) {
        if (!groupRepository.existsById(groupId)) {
            throw new IllegalArgumentException("Group not found");
        }
    }

    private ExpenseResponse toResponse(Expense expense, List<ExpenseSplit> splits) {
        List<ExpenseResponse.ShareResponse> shareResponses = splits.stream()
            .map(s -> new ExpenseResponse.ShareResponse(
                s.getMember().getId(), s.getMember().getName(), s.getShareAmount()))
            .toList();
        return new ExpenseResponse(expense.getId(), expense.getDescription(), expense.getAmount(),
            expense.getSplitType(), expense.getPaidBy().getId(), expense.getPaidBy().getName(),
            expense.getCreatedAt(), shareResponses);
    }
}