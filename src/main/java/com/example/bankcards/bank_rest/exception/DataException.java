package com.example.bankcards.bank_rest.exception;

public class DataException extends CardRestException
{
    public DataException()
    {
    }

    public DataException(String message)
    {
        super(message);
    }

    public DataException(String message, Throwable cause)
    {
        super(message, cause);
    }

    public DataException(Throwable cause)
    {
        super(cause);
    }

    public DataException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace)
    {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
