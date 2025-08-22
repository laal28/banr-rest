package com.example.bankcards.bank_rest.service;

import com.example.bankcards.bank_rest.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SessionService
{
    private final UserService userService;
    private final SecurityContextHolderStrategy securityContextHolderStrategy = SecurityContextHolder
                                                                                        .getContextHolderStrategy();

    public User getCurrentRequestAuthenticatedUser()
    {
        Authentication currentUser = this.securityContextHolderStrategy.getContext().getAuthentication();
        if (currentUser == null) {
            // This would indicate bad coding somewhere
            throw new AccessDeniedException(
                    "Can't change password as no Authentication object found in context " + "for current user.");
        }
        String username = currentUser.getName();

        return userService.findUserByUsername(username);
    }
}
