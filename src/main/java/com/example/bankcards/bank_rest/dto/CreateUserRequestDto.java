package com.example.bankcards.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

@Schema(description = "Request body for user creation")
public record CreateUserRequestDto(
        @Schema(description = "Username", example = "user")
        String username,
        @Schema(description = "Password", example = "password")
        String password,
        @Schema(description = "List of roles UUIDs")
        List<UUID> rolesUuids
) {}
