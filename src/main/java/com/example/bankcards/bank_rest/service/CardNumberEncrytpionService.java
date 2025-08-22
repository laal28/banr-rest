package com.example.bankcards.bank_rest.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class CardNumberEncrytpionService
{
    private final Cipher cardNumberEncryptor;
    private final Cipher cardNumberDecryptor;

    public String encryptCardNumber(String cardNumber)
    {
        try
        {
            return HexFormat.of().formatHex(cardNumberEncryptor.doFinal(cardNumber.getBytes(StandardCharsets.UTF_8)));
        } catch(IllegalBlockSizeException | BadPaddingException e)
        {
            throw new RuntimeException(e);
        }
    }

    public String decryptCardNumber(String encryptedCardNumber)
    {
        try
        {
            return new String(cardNumberDecryptor.doFinal(HexFormat.of().parseHex(encryptedCardNumber)));
        } catch(IllegalBlockSizeException | BadPaddingException e)
        {
            throw new RuntimeException(e);
        }
    }
}
