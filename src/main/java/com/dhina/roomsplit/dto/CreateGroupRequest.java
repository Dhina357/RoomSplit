package com.dhina.roomsplit.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record CreateGroupRequest(
    @NotBlank @Size(max=100) String groupName,
    @NotBlank @Size(max=80) String ownerName,
    @NotBlank @Email @Size(max=150) String ownerEmail
) {}