package com.example.bankcards.bank_rest.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class InvalidCredentialsException extends LoginException
{
    public InvalidCredentialsException() {
        super("Invalid credentials");
    }
}
