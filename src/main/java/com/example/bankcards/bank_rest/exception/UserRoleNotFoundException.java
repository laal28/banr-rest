package com.example.bankcards.bank_rest.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class UserRoleNotFoundException extends NotFoundException
{
    public UserRoleNotFoundException()
    {
    }

    public UserRoleNotFoundException(String message)
    {
        super(message);
    }

    public UserRoleNotFoundException(String message, Throwable cause)
    {
        super(message, cause);
    }

    public UserRoleNotFoundException(Throwable cause)
    {
        super(cause);
    }

    public UserRoleNotFoundException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace)
    {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
