package com.example.bankcards.bank_rest.dto;

import java.math.BigDecimal;

public record NewTransferRequestDto(
        String recipientCardNumber,
        String sourceCardNumber,
        BigDecimal amount
) {}
