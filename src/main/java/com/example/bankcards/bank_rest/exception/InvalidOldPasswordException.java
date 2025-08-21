package com.example.bankcards.bank_rest.exception;

public class InvalidOldPasswordException extends PasswordChangeException
{
    public InvalidOldPasswordException()
    {
        super("Old password mismatch.");
    }
}
