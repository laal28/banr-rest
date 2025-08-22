package com.example.bankcards.bank_rest.service;

import org.springframework.stereotype.Service;

@Service
public class PasswordGenerationService
{
    private static final char[] alphabet = "qwertyuiopasdfghjklzxcvbnm1234567890_=+-<>,.!@#$%^&*()[]{}"
                                                   .toCharArray();
    private static final int DEFAULT_PASSWORD_LENGTH = 10;
    public String generatePassword(int passwordLength)
    {
        StringBuilder password = new StringBuilder();
        for(int i = 0; i < passwordLength; i++)
            password.append(alphabet[(int) (Math.random() * (alphabet.length-1))]);
        return password.toString();
    }

    public String generatePassword()
    {
        return generatePassword(DEFAULT_PASSWORD_LENGTH);
    }
}
