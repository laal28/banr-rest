package com.example.bankcards.bank_rest.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "card")
public class Card
{
    @Id
    @Column(name = "number", nullable = false)
    private String id;

    @Column(name = "valid_until", nullable = false)
    private Instant validUntil;

    @ManyToOne
    @JoinColumn(name = "owner_uuid", nullable = false)
    private User owner;

    @Enumerated
    private CardStatus status;

    @Column(name = "deleted", nullable = false)
    private boolean deleted;

    @Column(name = "amount", precision = 18, scale = 2)
    private BigDecimal amount;

}