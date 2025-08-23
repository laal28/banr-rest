package com.example.bankcards.bank_rest.service;

import com.example.bankcards.bank_rest.entity.User;
import com.example.bankcards.bank_rest.entity.UserRole;
import com.example.bankcards.bank_rest.exception.UserIsDeletedException;
import com.example.bankcards.bank_rest.exception.UserRoleNotFoundException;
import com.example.bankcards.bank_rest.repository.UserRepository;
import com.example.bankcards.bank_rest.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService
{
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordGenerationService passwordGenerationService;
    private final CardService cardService;

    public User createUser(String username, String password, Set<UserRole> userRoles)
    {
        return userRepository.save(
                new User(
                        null,
                        username,
                        passwordEncoder.encode(password),
                        userRoles,
                        false
                )
        );
    }

    public User updateUser(User user)
    {
        return userRepository.save(user);
    }

    public User findUserByUsername(String username)
    {
        User user = userRepository.findByUsername(username);
        if(user != null && user.isDeleted())
            throw new UserIsDeletedException();

        return user;
    }

    public User findUserByUuid(UUID uuid)
    {
        User user = userRepository.findById(uuid).orElse(null);
        if(user != null && user.isDeleted())
            throw new UserIsDeletedException();

        return user;
    }

    public void updateUserPassword(UUID userUuid, String newPassword)
    {
        User user = findUserByUuid(userUuid);
        user.setPassword_hash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public void deleteUser(UUID userUuid)
    {
        User user = findUserByUuid(userUuid);
        user.setDeleted(true);
        user.setUsername("");
        cardService.blockAllCardsForUser(user.getUuid());
        updateUser(user);
    }

    public void deleteUser(String username)
    {
        deleteUser(findUserByUsername(username).getUuid());
    }

    public boolean userExist(String username)
    {
        User user = findUserByUsername(username);
        return user != null && !user.isDeleted();
    }

    public User createUser(String username, String password, List<UUID> rolesUuids)
    {
        return createUser(
            username,
            password,
            rolesUuids.stream().map(userRoleRepository::findById)
                    .map(optional -> optional.orElseThrow(
                            UserRoleNotFoundException::new
                    ))
                      .collect(Collectors.toSet())
        );
    }

    public String resetUserPassword(UUID userUuid)
    {
        String newPassword = passwordGenerationService.generatePassword();
        updateUserPassword(userUuid, newPassword);

        return newPassword;
    }
}
