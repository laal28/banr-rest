package com.example.bankcards.bank_rest.exception;

public class PasswordChangeException extends SecurityException
{
    public PasswordChangeException()
    {
    }

    public PasswordChangeException(String message)
    {
        super(message);
    }

    public PasswordChangeException(String message, Throwable cause)
    {
        super(message, cause);
    }

    public PasswordChangeException(Throwable cause)
    {
        super(cause);
    }

    public PasswordChangeException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace)
    {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
