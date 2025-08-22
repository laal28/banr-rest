package com.example.bankcards.bank_rest.service;

import com.example.bankcards.bank_rest.entity.CardStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAmount;

@Service
@RequiredArgsConstructor
public class CardsPolicyService
{
    public TemporalAmount getNewCardTtl()
    {
        return Duration.of(5 * 365, ChronoUnit.DAYS);
    }

    public CardStatus getNewCardStatus()
    {
        return CardStatus.NEW;
    }
}
