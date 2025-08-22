package com.example.bankcards.bank_rest.exception;

public class ExpiredCardException extends ForbiddenException
{
    public ExpiredCardException()
    {
        super("Card is expired!");
    }
}
