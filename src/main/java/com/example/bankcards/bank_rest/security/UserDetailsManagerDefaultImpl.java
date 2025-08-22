package com.example.bankcards.bank_rest.security;

import com.example.bankcards.bank_rest.entity.CardRestUserDetails;
import com.example.bankcards.bank_rest.entity.User;
import com.example.bankcards.bank_rest.entity.UserRole;
import com.example.bankcards.bank_rest.exception.InvalidOldPasswordException;
import com.example.bankcards.bank_rest.repository.UserRepository;
import com.example.bankcards.bank_rest.repository.UserRoleRepository;
import com.example.bankcards.bank_rest.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.core.log.LogMessage;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Log4j2
@Component
@RequiredArgsConstructor
public class UserDetailsManagerDefaultImpl implements UserDetailsManager
{
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final UserRoleRepository userRoleRepository;
    private final SecurityContextHolderStrategy securityContextHolderStrategy = SecurityContextHolder
                                                                                        .getContextHolderStrategy();

    @Override
    public void createUser(UserDetails user)
    {
        userService.createUser(
                user.getUsername(),
                user.getPassword(),
                mapUserAuthorities(user.getAuthorities())
        );
    }

    @Override
    public void updateUser(UserDetails user)
    {
        User userFromDb = userService.findUserByUsername(user.getUsername());

        userFromDb.setUsername(user.getUsername());
        userFromDb.setPassword_hash(user.getPassword());
        userFromDb.setUserRoles(
                mapUserAuthorities(user.getAuthorities())
        );

        userService.updateUser(userFromDb);
    }

    private Set<UserRole> mapUserAuthorities(Collection<? extends GrantedAuthority> authorities)
    {
        return authorities
                   .stream()
                   .map(GrantedAuthority::getAuthority)
                   .map(userRoleRepository::findByName)
                   .collect(Collectors.toSet());
    }

    @Override
    public void deleteUser(String username)
    {
        userService.deleteUser(username);
    }

    @Override
    public void changePassword(String oldPassword, String newPassword)
    {
        Authentication currentUser = this.securityContextHolderStrategy.getContext().getAuthentication();
        if (currentUser == null) {
            // This would indicate bad coding somewhere
            throw new AccessDeniedException(
                    "Can't change password as no Authentication object found in context " + "for current user.");
        }
        String username = currentUser.getName();

        log.debug("Changing password for user '{}'", username);

        User user = userService.findUserByUsername(username);

        if(!passwordEncoder.encode(oldPassword).equals(user.getPassword_hash()))
            throw new InvalidOldPasswordException();

        userService.updateUserPassword(user.getUuid(), newPassword);
    }

    @Override
    public boolean userExists(String username)
    {
        return userService.userExist(username);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {
        return new CardRestUserDetails(userService.findUserByUsername(username));
    }
}
