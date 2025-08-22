package com.example.bankcards.bank_rest.controller;

import com.example.bankcards.bank_rest.dto.CreateCardRequestDto;
import com.example.bankcards.bank_rest.dto.CreateCardResponseDto;
import com.example.bankcards.bank_rest.dto.CreateUserRequestDto;
import com.example.bankcards.bank_rest.dto.CreateUserResponseDto;
import com.example.bankcards.bank_rest.entity.User;
import com.example.bankcards.bank_rest.entity.UserRole;
import com.example.bankcards.bank_rest.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Card management", description = "API for cards management")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/cards")
public class CardManagementController
{
    private final CardService cardService;

    @Operation(summary = "Create card")
    @ApiResponse(description = "Card creation result")
    @PostMapping("/create")
    public CreateCardResponseDto createCard(
            @RequestBody
            CreateCardRequestDto createUserRequest
    )
    {
        var cardCreationResult = cardService.createCard(createUserRequest.ownerUuid());
        return new CreateCardResponseDto(
                cardCreationResult.cardNumber(),
                cardCreationResult.validUntil(),
                cardCreationResult.status().name(),
                cardCreationResult.ownerUuid()
        );
    }
}
