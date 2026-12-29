package com.dhina.roomsplit.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record JoinGroupRequest(
    @NotBlank String inviteCode,
    @NotBlank @Size(max=80) String name,
    @NotBlank @Email @Size(max=150) String email
) {}