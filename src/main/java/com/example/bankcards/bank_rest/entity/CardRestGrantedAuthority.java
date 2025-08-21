package com.example.bankcards.bank_rest.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;

@NoArgsConstructor
@AllArgsConstructor
public class CardRestGrantedAuthority implements GrantedAuthority
{
    private UserRole userRole;

    @Override
    public String getAuthority()
    {
        return userRole.getName();
    }
}
