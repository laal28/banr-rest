package com.example.bankcards.bank_rest.exception;

public class CardIsAlreadyActicatedException extends ForbiddenException
{
    public CardIsAlreadyActicatedException()
    {
        super("Card is already activated");
    }
}
