package com.example.bankcards.bank_rest.dto;

public record TransferResultResponseDto(
        TransferStatus status
) {
    public static enum TransferStatus
    {
        SUCCESS
    }
}
