package com.example.bankcards.bank_rest.config;

import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

import javax.crypto.Cipher;
import javax.crypto.NoSuchPaddingException;

import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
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
    @Lazy
    public KeyFactory carnNumberKeyFactory() throws NoSuchAlgorithmException
    {
        return KeyFactory.getInstance("RSA");
    }

    @Bean
    public PublicKey cardNumberCryptoPublicKey(
            @Value("${crypto.cards.public}")
            String publicKey,
            KeyFactory carnNumberKeyFactory
    ) throws InvalidKeySpecException
    {
        log.info("Loaded public key from properties");
        return carnNumberKeyFactory.generatePublic(
                new X509EncodedKeySpec(Base64.getDecoder().decode(publicKey)));
    }

    @Bean
    public PrivateKey cardNumberCryptoPrivateKey(
            @Value("${crypto.cards.private}")
            String privateKey,
            KeyFactory carnNumberKeyFactory
    ) throws InvalidKeySpecException
    {
        log.info("Loaded private key from properties");
        return carnNumberKeyFactory.generatePrivate(
                new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKey)));
    }
}
