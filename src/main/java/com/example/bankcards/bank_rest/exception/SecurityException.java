package com.example.bankcards.bank_rest.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class SecurityException extends CardRestException
{
    public SecurityException()
    {
    }

    public SecurityException(String message)
    {
        super(message);
    }

    public SecurityException(String message, Throwable cause)
    {
        super(message, cause);
    }

    public SecurityException(Throwable cause)
    {
        super(cause);
    }

    public SecurityException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace)
    {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
