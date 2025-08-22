package com.example.bankcards.bank_rest.controller;

import com.example.bankcards.bank_rest.dto.CreateUserRequestDto;
import com.example.bankcards.bank_rest.dto.CreateUserResponseDto;
import com.example.bankcards.bank_rest.entity.CardRestUserDetails;
import com.example.bankcards.bank_rest.entity.User;
import com.example.bankcards.bank_rest.entity.UserRole;
import com.example.bankcards.bank_rest.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "User administration", description = "API for user administration")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/usermanagement")
public class UserAdministrationController
{
    private final UserService userDetailsManager;

    @Operation(summary = "Create user")
    @ApiResponse(description = "User creation result")
    @PostMapping("/create")
    public CreateUserResponseDto createUser(
            @RequestBody
            CreateUserRequestDto createUserRequest
    )
    {
        User user = userDetailsManager.createUser(
                        createUserRequest.username(),
                        createUserRequest.password(),
                        createUserRequest.rolesUuids()
        );

        return new CreateUserResponseDto(
                user.getUsername(),
                user.getUserRoles().stream().map(UserRole::getUuid).toList()
        );
    }
}
