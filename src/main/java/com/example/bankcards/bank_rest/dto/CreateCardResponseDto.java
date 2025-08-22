package com.example.bankcards.bank_rest.dto;

import java.time.Instant;
import java.util.UUID;

public record CreateCardResponseDto(
        String cardNumber,
        Instant validUntil,
        String status,
        UUID ownerUuid
) {
}
