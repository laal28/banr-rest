package com.example.bankcards.bank_rest.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class CardIsBlockedException extends ForbiddenException
{
    public CardIsBlockedException()
    {
        super("Card is blocked.");
    }
}
