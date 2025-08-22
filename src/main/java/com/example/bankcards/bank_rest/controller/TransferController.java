package com.example.bankcards.bank_rest.controller;


import com.example.bankcards.bank_rest.dto.CreateCardRequestDto;
import com.example.bankcards.bank_rest.dto.CreateCardResponseDto;
import com.example.bankcards.bank_rest.dto.NewTransferRequestDto;
import com.example.bankcards.bank_rest.dto.TransferResultResponseDto;
import com.example.bankcards.bank_rest.service.SessionService;
import com.example.bankcards.bank_rest.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Transfer API", description = "API for transfers")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/transfer")
public class TransferController
{
    private final SessionService sessionService;
    private final TransferService transferService;

    @Operation(summary = "Perform transfer")
    @ApiResponse(description = "Transfer result")
    @PostMapping("/send")
    public TransferResultResponseDto send(
            @RequestBody
            NewTransferRequestDto newTransferRequestDto
    )
    {
        var result = transferService.performTransfer(
                newTransferRequestDto.recipientCardNumber(),
                newTransferRequestDto.sourceCardNumber(),
                newTransferRequestDto.amount(),
                sessionService.getCurrentRequestAuthenticatedUser()
        );

        return new TransferResultResponseDto(
                TransferResultResponseDto.TransferStatus.SUCCESS
        );
    }
}
