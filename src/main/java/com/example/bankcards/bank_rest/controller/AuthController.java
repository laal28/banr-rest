package com.example.bankcards.bank_rest.controller;

import com.example.bankcards.bank_rest.dto.GetTokenRequestDto;
import com.example.bankcards.bank_rest.dto.GetTokenResponseDto;
import com.example.bankcards.bank_rest.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/")
public class AuthController
{
    private final AuthService authService;

    @PostMapping("/authenticate")
    public GetTokenResponseDto authenticateWithToken(@RequestBody GetTokenRequestDto request) {
        return authService.authenticateWithToken(request);
    }
}
