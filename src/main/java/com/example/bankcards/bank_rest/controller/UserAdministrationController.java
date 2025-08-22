package com.example.bankcards.bank_rest.controller;

import com.example.bankcards.bank_rest.dto.CreateUserRequestDto;
import com.example.bankcards.bank_rest.dto.CreateUserResponseDto;
import com.example.bankcards.bank_rest.entity.User;
import com.example.bankcards.bank_rest.entity.UserRole;
import com.example.bankcards.bank_rest.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "User administration", description = "API for user administration")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users/management")
public class UserAdministrationController
{
    private final UserService userService;

    @Operation(summary = "Create user")
    @ApiResponse(description = "User creation result")
    @PostMapping("/create")
    public CreateUserResponseDto createUser(
            @RequestBody
            CreateUserRequestDto createUserRequest
    )
    {
        User user = userService.createUser(
                        createUserRequest.username(),
                        createUserRequest.password(),
                        createUserRequest.rolesUuids()
        );

        return new CreateUserResponseDto(
                user.getUsername(),
                user.getUuid(),
                user.getUserRoles().stream().map(UserRole::getUuid).toList()
        );
    }

    @Operation(summary = "Delete user")
    @DeleteMapping("/{userUuid}")
    public void deleteUser(
            @PathVariable
            UUID userUuid
    )
    {
        userService.deleteUser(userUuid);
    }

    @Operation(summary = "Create user")
    @ApiResponse(description = "User creation result")
    @PutMapping("/{userUuid}/resetpassword")
    public String resetUserPassword(
            @PathVariable
            UUID userUuid
    )
    {
        return userService.resetUserPassword(userUuid);
    }
}
