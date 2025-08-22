package com.example.bankcards.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request for obtaining token with username/password")
public record GetTokenRequestDto(
        @Schema(description = "username", example = "admin")
        String username,
        @Schema(description = "password", example = "admin")
        String password
){}
