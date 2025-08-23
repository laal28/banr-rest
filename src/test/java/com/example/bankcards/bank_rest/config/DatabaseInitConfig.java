package com.example.bankcards.bank_rest.config;

import com.example.bankcards.bank_rest.entity.UserRole;
import com.example.bankcards.bank_rest.repository.UserRoleRepository;
import com.example.bankcards.bank_rest.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;

import java.util.List;

@TestConfiguration
public class DatabaseInitConfig
{

    DatabaseInitConfig(
            UserService userService,
            UserRoleRepository userRoleRepository
    ) {
        UserRole admin = userRoleRepository.save(
                new UserRole(
                        null,
                        "ADMIN"
                )
        );
        UserRole user = userRoleRepository.save(
                new UserRole(
                        null,
                        "USER"
                )
        );
        userService.createUser(
                "user1",
                "user1",
                List.of(user.getUuid())
        );
        userService.createUser(
                "user2",
                "user2",
                List.of(user.getUuid())
        );
        userService.createUser(
                "admin",
                "admin",
                List.of(admin.getUuid())
        );
    }
}
