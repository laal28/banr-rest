package com.example.bankcards.bank_rest.dto;

import com.example.bankcards.bank_rest.entity.CardStatus;

import java.time.Instant;
import java.util.UUID;

public record CardCreationResultDto(
        String cardNumber,
        Instant validUntil,
        CardStatus status,
        UUID ownerUuid
) {
}
