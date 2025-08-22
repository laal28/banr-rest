package com.example.bankcards.bank_rest.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class TokenService
{
    private final JwtEncoder jwtEncoder;
    private final String jwtIssuer;

    public TokenService(
            JwtEncoder jwtEncoder,
            @Value("security.jwt.issuer-url")
            String jwtIssuer)
    {
        this.jwtEncoder = jwtEncoder;
        this.jwtIssuer = jwtIssuer;
    }

    public String generateToken(String subject, List<String> permissions) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                                          .subject(subject)
                                          .issuer(jwtIssuer)
                                          .issuedAt(now)
                                          .expiresAt(now.plus(1, ChronoUnit.HOURS))
                                          .claim("scope", permissions)
                                          .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                         .getTokenValue();
    }
}
