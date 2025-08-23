package com.example.bankcards.bank_rest.service;

import com.example.bankcards.bank_rest.dto.CardCreationResultDto;
import com.example.bankcards.bank_rest.dto.CardInfoDto;
import com.example.bankcards.bank_rest.entity.Card;
import com.example.bankcards.bank_rest.entity.CardStatus;
import com.example.bankcards.bank_rest.entity.User;
import com.example.bankcards.bank_rest.exception.*;
import com.example.bankcards.bank_rest.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
public class CardService
{
    private final CardRepository cardRepository;
    private final UserService userService;
    private final CardsPolicyService cardsPolicyService;
    private final CardNumberGenerationService cardNumberGenerationService;
    private final CardNumberEncrytpionService cardNumberEncrytpionService;

    public CardService(
            CardRepository cardRepository,
            @Lazy
            UserService userService,
            CardsPolicyService cardsPolicyService,
            CardNumberGenerationService cardNumberGenerationService,
            CardNumberEncrytpionService cardNumberEncrytpionService
    )
    {
        this.cardRepository = cardRepository;
        this.userService = userService;
        this.cardsPolicyService = cardsPolicyService;
        this.cardNumberGenerationService = cardNumberGenerationService;
        this.cardNumberEncrytpionService = cardNumberEncrytpionService;
    }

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
                        false,
                        BigDecimal.ZERO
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
        blockCard(card);
    }

    public void deleteCard(String cardNumber)
    {
        Card card = findCardByNumber(cardNumber);
        if(!card.getStatus().equals(CardStatus.BLOCKED))
            card.setStatus(CardStatus.BLOCKED);

        card.setDeleted(true);

        cardRepository.save(card);
    }

    public boolean checkUserCardOwnership(String cardNumber, User user)
    {
        return findCardByNumber(cardNumber).getOwner().equals(user);
    }

    @Transactional
    public void updateCardsBalances(Card sourceCard, Card recipientCard, BigDecimal amount)
    {
        if(sourceCard.getAmount().compareTo(amount) < 0)
            throw new InsufficientBalanceException();
        if(sourceCard.getValidUntil().isBefore(Instant.now()) ||
           recipientCard.getValidUntil().isBefore(Instant.now()))
            throw new ExpiredCardException();

        if(sourceCard.isDeleted() || sourceCard.getStatus().equals(CardStatus.BLOCKED))
            throw new CardIsBlockedException();
        if(recipientCard.isDeleted() || recipientCard.getStatus().equals(CardStatus.BLOCKED))
            throw new CardIsBlockedException();

        if(sourceCard.getStatus().equals(CardStatus.NEW))
            throw new NotActiveCardException();
        if(recipientCard.getStatus().equals(CardStatus.NEW))
            throw new NotActiveCardException();

        sourceCard.setAmount(sourceCard.getAmount().subtract(amount));
        recipientCard.setAmount(recipientCard.getAmount().add(amount));

        cardRepository.save(sourceCard);
        cardRepository.save(recipientCard);
    }

    public Page<CardInfoDto> getAllCardsForUser(User owner, Pageable pageable)
    {
        return cardRepository.findByOwner(owner, pageable)
                       .map(card -> new CardInfoDto(
                               cardNumberEncrytpionService.decryptCardNumber(card.getId()),
                               card.getOwner().getUuid(),
                               card.getAmount(),
                               card.getStatus()
                       ));
    }

    public CardInfoDto findCardInfoByNumber(String cardNumber)
    {
        var card = findCardByNumber(cardNumber);
        return new CardInfoDto(
                cardNumberEncrytpionService.decryptCardNumber(card.getId()),
                card.getOwner().getUuid(),
                card.getAmount(),
                card.getStatus()
        );
    }

    public void blockAllCardsForUser(UUID uuid)
    {
        cardRepository.findByOwner_Uuid(uuid)
                .forEach(this::blockCard);
    }

    private void blockCard(Card card)
    {
        if(card.getStatus().equals(CardStatus.BLOCKED))
            throw new CardIsBlockedException();

        card.setStatus(CardStatus.BLOCKED);

        cardRepository.save(card);
    }
}
