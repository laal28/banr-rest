package com.example.bankcards.bank_rest.security;

import com.example.bankcards.bank_rest.entity.CardRestUserDetails;
import com.example.bankcards.bank_rest.entity.User;
import com.example.bankcards.bank_rest.entity.UserRole;
import com.example.bankcards.bank_rest.exception.InvalidOldPasswordException;
import com.example.bankcards.bank_rest.repository.UserRepository;
import com.example.bankcards.bank_rest.repository.UserRoleRepository;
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
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final SecurityContextHolderStrategy securityContextHolderStrategy = SecurityContextHolder
                                                                                        .getContextHolderStrategy();
    private final PasswordEncoder passwordEncoder;

    @Override
    public void createUser(UserDetails user)
    {
        userRepository.save(new User(
                null,
                user.getUsername(),
                passwordEncoder.encode(user.getPassword()),
                mapUserAuthorities(user.getAuthorities()))
        );
    }

    @Override
    public void updateUser(UserDetails user)
    {
        User userFromDb = userRepository.findByUsername(user.getUsername());

        userFromDb.setUsername(user.getUsername());
        userFromDb.setPassword_hash(user.getPassword());
        userFromDb.setUserRoles(
                mapUserAuthorities(user.getAuthorities())
        );

        userRepository.save(userFromDb);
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
        userRepository.deleteByUsername(username);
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

        User user = userRepository.findByUsername(username);

        if(!passwordEncoder.encode(oldPassword).equals(user.getPassword_hash()))
            throw new InvalidOldPasswordException();

        user.setPassword_hash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Override
    public boolean userExists(String username)
    {
        return userRepository.existsByUsername(username);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {
        return new CardRestUserDetails(userRepository.findByUsername(username));
    }
}
