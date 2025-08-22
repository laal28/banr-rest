package com.example.bankcards.bank_rest.dto;

import java.util.UUID;

public record CreateCardRequestDto(
        UUID ownerUuid
) {}
