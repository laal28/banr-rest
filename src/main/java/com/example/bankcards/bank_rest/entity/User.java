package com.example.bankcards.bank_rest.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user_info")
public class User
{
    @Id
    @UuidGenerator
    @Column(name = "uuid", nullable = false)
    private UUID uuid;

    @Column(name = "username", length = 50)
    private String username;

    @Column(name = "password_hash", length = 256)
    private String password_hash;

    @ManyToMany
    @JoinTable(name = "user_userRoles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "user_role_id"))
    private Set<UserRole> userRoles = new LinkedHashSet<>();

}