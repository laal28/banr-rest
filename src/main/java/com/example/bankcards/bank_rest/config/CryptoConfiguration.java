package com.example.bankcards.bank_rest.config;

import lombok.extern.log4j.Log4j2;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.Cipher;
import javax.crypto.NoSuchPaddingException;

import java.security.*;
import java.util.Base64;

@Log4j2
@Configuration
public class CryptoConfiguration
{
    @Bean
    public Cipher cardNumberEncryptor(
            PrivateKey privateKey
    ) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException
    {
        Cipher cipher
                = Cipher.getInstance("RSA");

        cipher.init(
                Cipher.ENCRYPT_MODE, privateKey);

        return cipher;
    }

    @Bean
    public Cipher cardNumberDecryptor(
            PublicKey cardNumberCryptoPublicKey
    ) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException
    {
        Cipher cipher
                = Cipher.getInstance("RSA");

        cipher.init(Cipher.DECRYPT_MODE,
                    cardNumberCryptoPublicKey);

        return cipher;
    }

    @Bean
    public PublicKey cardNumberCryptoPublicKey(
            KeyPair cardNumberCryptoKeyPair
    )
    {
        return cardNumberCryptoKeyPair.getPublic();
    }

    @Bean
    public PrivateKey cardNumberCryptoPrivateKey(
            KeyPair cardNumberCryptoKeyPair
    )
    {
        return cardNumberCryptoKeyPair.getPrivate();
    }

    @Bean
    public KeyPair cardNumberCryptoKeyPair() throws NoSuchAlgorithmException
    {
        SecureRandom secureRandom
                = new SecureRandom();
        KeyPairGenerator keyPairGenerator
                = KeyPairGenerator.getInstance("RSA");

        keyPairGenerator.initialize(
                2048, secureRandom);
        KeyPair keyPair = keyPairGenerator
                       .generateKeyPair();

        // TODO: Remove secrets logging
        log.info(
                """
                        ===================================================
                        Generated new RSA key pair: private: {} , public: {}
                        ====================================================""",
                Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded()),
                Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded()));

        return keyPair;
    }
}
