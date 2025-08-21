package com.example.bankcards.bank_rest.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class UserNotFoundException extends LoginException
{
    public UserNotFoundException(String username)
    {
        super("User with username " + username + " not found.");
    }
}
