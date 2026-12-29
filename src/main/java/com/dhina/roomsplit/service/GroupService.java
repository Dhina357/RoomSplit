package com.dhina.roomsplit.service;

import com.dhina.roomsplit.dto.*;
import com.dhina.roomsplit.entity.*;
import com.dhina.roomsplit.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;
import java.util.UUID;

@Service
public class GroupService {
    private final ExpenseGroupRepository groupRepository;
    private final GroupMemberRepository memberRepository;

    public GroupService(ExpenseGroupRepository groupRepository, GroupMemberRepository memberRepository) {
        this.groupRepository = groupRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public GroupResponse createGroup(CreateGroupRequest request) {
        String code = UUID.randomUUID().toString().replace("-", "")
            .substring(0, 8).toUpperCase(Locale.ROOT);
        ExpenseGroup group = groupRepository.save(new ExpenseGroup(
            request.groupName().trim(), code));
        GroupMember owner = memberRepository.save(new GroupMember(
            group, request.ownerName().trim(), request.ownerEmail().trim().toLowerCase(Locale.ROOT)));
        return response(group, owner);
    }

    @Transactional
    public GroupResponse joinGroup(JoinGroupRequest request) {
        String code = request.inviteCode().trim().toUpperCase(Locale.ROOT);
        ExpenseGroup group = groupRepository.findByInviteCode(code)
            .orElseThrow(() -> new IllegalArgumentException("Invalid invite code"));
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (memberRepository.existsByGroupIdAndEmailIgnoreCase(group.getId(), email)) {
            throw new IllegalArgumentException("This email is already a member of the group");
        }
        GroupMember member = memberRepository.save(new GroupMember(
            group, request.name().trim(), email));
        return response(group, member);
    }

    private GroupResponse response(ExpenseGroup group, GroupMember member) {
        return new GroupResponse(group.getId(), group.getName(), group.getInviteCode(),
            member.getId(), member.getName(), member.getEmail());
    }
}