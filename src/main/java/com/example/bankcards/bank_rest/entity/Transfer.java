package com.example.bankcards.bank_rest.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "transfer")
public class Transfer
{
    @Id
    @UuidGenerator
    @Column(name = "uuid", nullable = false)
    private UUID uuid;

    @ManyToOne
    @JoinColumn(name = "from_card_number")
    private Card fromCard;

    @ManyToOne
    @JoinColumn(name = "to_card_number")
    private Card toCard;

    @Column(name = "amount", precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name = "created_at")
    private Instant createdAt;

}