package com.example.bankcards.bank_rest.service;

import org.springframework.stereotype.Service;

@Service
public class CardNumberGenerationService
{
    private static final int CARD_NUMBER_LENGTH = 16;
    public String generateCardNumber()
    {
        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < CARD_NUMBER_LENGTH; i++)
            sb.append((int)Math.abs(Math.random() * 9));
        return sb.toString();
    }
}
