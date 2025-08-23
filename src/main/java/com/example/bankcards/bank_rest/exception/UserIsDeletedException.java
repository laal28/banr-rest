package com.example.bankcards.bank_rest.exception;

public class UserIsDeletedException extends CardRestException
{
    public UserIsDeletedException()
    {
        super("User is deleted");
    }
}
