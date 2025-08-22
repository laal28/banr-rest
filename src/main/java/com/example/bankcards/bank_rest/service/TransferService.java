package com.example.bankcards.bank_rest.service;

import com.example.bankcards.bank_rest.entity.Card;
import com.example.bankcards.bank_rest.entity.Transfer;
import com.example.bankcards.bank_rest.entity.User;
import com.example.bankcards.bank_rest.exception.CannotTransferToSameCardException;
import com.example.bankcards.bank_rest.exception.ForbiddenException;
import com.example.bankcards.bank_rest.repository.TransferRepository;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class TransferService
{
    private final TransferRepository transferRepository;
    private final CardService cardService;

    @Transactional
    public Transfer performTransfer(
            String recipientCardNumber,
            String sourceCardNumber,
            BigDecimal amount,
            User sender
    )
    {
        if(sourceCardNumber.equals(recipientCardNumber))
            throw new CannotTransferToSameCardException();

        if(!cardService.checkUserCardOwnership(sourceCardNumber, sender) ||
           !cardService.checkUserCardOwnership(recipientCardNumber, sender))
            throw new ForbiddenException("User trying to send from card that they don't own!");

        Card sourceCard = cardService.findCardByNumber(sourceCardNumber);
        Card recipientCard = cardService.findCardByNumber(recipientCardNumber);

        cardService.updateCardsBalances(sourceCard, recipientCard, amount);

        return transferRepository.save(
                new Transfer(
                        null,
                        sourceCard,
                        recipientCard,
                        amount,
                        Instant.now()
                )
        );
    }
}
