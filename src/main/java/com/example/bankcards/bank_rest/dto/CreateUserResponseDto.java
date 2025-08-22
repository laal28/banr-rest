package com.example.bankcards.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

@Schema(description = "Response with newly created user info")
public record CreateUserResponseDto(
        @Schema(description = "Username", example = "user")
        String username,
        @Schema(description = "User UUID", example = "300ee4a7-82be-494d-bda8-ab39185d0b30")
        UUID uuid,
        @Schema(description = "List of roles UUIDs")
        List<UUID> rolesUuids
) {}
