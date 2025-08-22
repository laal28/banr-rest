package com.example.bankcards.bank_rest.controller;

import com.example.bankcards.bank_rest.dto.NewTransferRequestDto;
import com.example.bankcards.bank_rest.dto.TransferResultResponseDto;
import com.example.bankcards.bank_rest.dto.UserGetCardInfoResponseDto;
import com.example.bankcards.bank_rest.service.CardService;
import com.example.bankcards.bank_rest.service.SessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@Tag(name = "User cards management API", description = "API for cards management for users")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/cards")
public class UserCardController
{
    public static final String CARD_MASKED_SUFFIX = " **** **** **** ****";
    private final SessionService sessionService;
    private final CardService cardService;

    @Operation(summary = "Get cards")
    @ApiResponse(description = "Cards list")
    @GetMapping("/list")
    public Page<UserGetCardInfoResponseDto> getCardsList(
            Pageable pageable
    )
    {
        return cardService
                       .getAllCardsForUser(
                               sessionService.getCurrentRequestAuthenticatedUser(),
                               pageable
                       ).map(cardInfoDto -> new UserGetCardInfoResponseDto(
                               cardInfoDto.number().substring(0, 4).concat(CARD_MASKED_SUFFIX),
                               cardInfoDto.status(),
                               cardInfoDto.balance()
                ));
    }

    @Operation(summary = "Get card info")
    @ApiResponse(description = "Card info")
    @GetMapping("/{cardNumber}")
    public UserGetCardInfoResponseDto getCardInfo(
            @PathVariable String cardNumber
    )
    {
        cardService.checkUserCardOwnership(cardNumber, sessionService.getCurrentRequestAuthenticatedUser());
        var card = cardService.findCardInfoByNumber(cardNumber);
        return new UserGetCardInfoResponseDto(
                card.number().substring(0, 4).concat(CARD_MASKED_SUFFIX),
                card.status(),
                card.balance()
        );
    }

    @Operation(summary = "Request block")
    @PostMapping("/{cardNumber}/requestblock")
    public void getCardsList(
            @PathVariable
            String cardNumber
    )
    {
        // TODO: Maybe add proposals system
        cardService.blockCard(cardNumber);
    }
}
