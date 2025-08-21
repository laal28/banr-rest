package com.example.bankcards.bank_rest.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class CardRestException extends RuntimeException
{
    public CardRestException()
    {
    }

    public CardRestException(String message)
    {
        super(message);
    }

    public CardRestException(String message, Throwable cause)
    {
        super(message, cause);
    }

    public CardRestException(Throwable cause)
    {
        super(cause);
    }

    public CardRestException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace)
    {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
