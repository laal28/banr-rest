package com.example.bankcards.bank_rest.dto;

public record GetTokenRequestDto(
        String username,
        String password
){}
