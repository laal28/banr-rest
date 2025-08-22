package com.example.bankcards.bank_rest.controller;

import com.example.bankcards.bank_rest.dto.GetTokenRequestDto;
import com.example.bankcards.bank_rest.dto.GetTokenResponseDto;
import com.example.bankcards.bank_rest.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Authentication", description = "API for obtaining token")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/")
public class AuthController
{
    private final AuthService authService;

    @Operation(summary = "Get JWT")
    @ApiResponse(description = "JWT")
    @PostMapping("/authenticate")
    public GetTokenResponseDto authenticateWithToken(
            @RequestBody
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Credentials",
                    required = true
            )
            GetTokenRequestDto request
    ) {
        return authService.authenticateWithToken(request);
    }
}
