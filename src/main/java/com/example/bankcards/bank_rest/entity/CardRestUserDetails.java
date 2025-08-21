package com.example.bankcards.bank_rest.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
public class CardRestUserDetails implements UserDetails
{
    private User user;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities()
    {
        return user.getUserRoles().stream().map(CardRestGrantedAuthority::new).toList();
    }

    @Override
    public String getPassword()
    {
        return user.getPassword_hash();
    }

    @Override
    public String getUsername()
    {
        return user.getUsername();
    }
}
