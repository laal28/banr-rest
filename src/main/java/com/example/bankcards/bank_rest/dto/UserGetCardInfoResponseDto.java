package com.example.bankcards.bank_rest.dto;

import com.example.bankcards.bank_rest.entity.CardStatus;

import java.math.BigDecimal;

public record UserGetCardInfoResponseDto(
        String number,
        CardStatus status,
        BigDecimal amount
){}
