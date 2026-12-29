package com.dhina.roomsplit.dto;
public record GroupResponse(Long groupId, String groupName, String inviteCode,
                            Long memberId, String memberName, String memberEmail) {}