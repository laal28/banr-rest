package com.example.bankcards.bank_rest.service;

import com.example.bankcards.bank_rest.dto.GetTokenRequestDto;
import com.example.bankcards.bank_rest.dto.GetTokenResponseDto;
import com.example.bankcards.bank_rest.exception.InvalidCredentialsException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Log4j2
@Service
@RequiredArgsConstructor
public class AuthService
{
    private final TokenService tokenService;
    private final UserDetailsManager userDetailsManager;
    private final PasswordEncoder passwordEncoder;

    public GetTokenResponseDto authenticateWithToken(GetTokenRequestDto tokenRequest) {
        final UserDetails userDetails;
        try {
            userDetails = userDetailsManager.loadUserByUsername(tokenRequest.username());
        } catch (UsernameNotFoundException e) {
            // Log specific error for debugging/monitoring
            log.trace("User not found: {}", tokenRequest.username());
            // Return generic message to client for security
            throw new UsernameNotFoundException(tokenRequest.username());
        }

        // SECURITY RISK: Using plain text password comparison because we're using
        // InMemoryUserDetailsManager with non-encoded passwords.
        // In production use: passwordEncoder.matches(tokenRequest.password(), userDetails.getPassword())
        if (!passwordEncoder.matches(tokenRequest.password(), userDetails.getPassword())) {
            // Log the specific error for debugging/monitoring
            log.trace("Password mismatch for user: {}", tokenRequest.username());
            // Return generic message to client for security
            throw new InvalidCredentialsException();
        }
        var permissions = extractPermissions(userDetails);
        var jwt = tokenService.generateToken(userDetails.getUsername(), permissions);
        return new GetTokenResponseDto(jwt);
    }

    private List<String> extractPermissions(UserDetails userDetails) {
        return userDetails
                       .getAuthorities()
                       .stream()
                       .map(GrantedAuthority::getAuthority)
                       .toList();
    }
}
