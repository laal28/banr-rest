package com.example.bankcards.bank_rest.dto;

import com.example.bankcards.bank_rest.entity.CardStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record CardInfoDto(
        String number,
        UUID ownerId,
        BigDecimal balance,
        CardStatus status
) {}
