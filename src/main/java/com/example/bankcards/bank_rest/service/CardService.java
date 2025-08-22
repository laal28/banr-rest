package com.example.bankcards.bank_rest.service;

import com.example.bankcards.bank_rest.dto.CardCreationResultDto;
import com.example.bankcards.bank_rest.dto.CreateCardResponseDto;
import com.example.bankcards.bank_rest.entity.Card;
import com.example.bankcards.bank_rest.entity.CardStatus;
import com.example.bankcards.bank_rest.exception.CardIsAlreadyActicatedException;
import com.example.bankcards.bank_rest.exception.CardIsBlockedException;
import com.example.bankcards.bank_rest.exception.CardNotFoundException;
import com.example.bankcards.bank_rest.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CardService
{
    private final CardRepository cardRepository;
    private final UserService userService;
    private final CardsPolicyService cardsPolicyService;
    private final CardNumberGenerationService cardNumberGenerationService;
    private final CardNumberEncrytpionService cardNumberEncrytpionService;

    private String generateCardNumber()
    {
        String number = cardNumberGenerationService.generateCardNumber();
        for(;cardRepository.existsById(number);number = cardNumberGenerationService.generateCardNumber());
        return number;
    }

    public CardCreationResultDto createCard(UUID uuid)
    {
        String cardNumber = generateCardNumber();
        Card card = cardRepository.save(
                new Card(
                        cardNumberEncrytpionService.encryptCardNumber(cardNumber),
                        Instant.now().plus(cardsPolicyService.getNewCardTtl()),
                        userService.findUserByUuid(uuid),
                        cardsPolicyService.getNewCardStatus(),
                        false
                )
        );

        return new CardCreationResultDto(
                cardNumber,
                card.getValidUntil(),
                card.getStatus(),
                card.getOwner().getUuid()
        );
    }

    public Card findCardByNumber(String cardNumber)
    {
        return cardRepository.findById(
                cardNumberEncrytpionService.encryptCardNumber(cardNumber)
        ).orElseThrow(CardNotFoundException::new);
    }

    public void activateCard(String cardNumber)
    {
        Card card = findCardByNumber(cardNumber);
        if(card.getStatus().equals(CardStatus.BLOCKED))
            throw new CardIsBlockedException();
        if(card.getStatus().equals(CardStatus.ACTIVE))
            throw new CardIsAlreadyActicatedException();

        card.setStatus(CardStatus.ACTIVE);

        cardRepository.save(card);
    }

    public void blockCard(String cardNumber)
    {
        Card card = findCardByNumber(cardNumber);
        if(card.getStatus().equals(CardStatus.BLOCKED))
            throw new CardIsBlockedException();

        card.setStatus(CardStatus.BLOCKED);

        cardRepository.save(card);
    }

    public void deleteCard(String cardNumber)
    {
        Card card = findCardByNumber(cardNumber);
        if(!card.getStatus().equals(CardStatus.BLOCKED))
            card.setStatus(CardStatus.BLOCKED);

        card.setDeleted(true);

        cardRepository.save(card);
    }
}
