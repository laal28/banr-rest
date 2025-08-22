package com.example.bankcards.bank_rest.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_ACCEPTABLE)
public class CannotTransferToSameCardException extends TransferException
{
    public CannotTransferToSameCardException()
    {
        super("Cannot transfer to the same card");
    }
}
