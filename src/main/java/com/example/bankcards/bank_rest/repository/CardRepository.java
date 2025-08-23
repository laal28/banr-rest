package com.example.bankcards.bank_rest.repository;

import com.example.bankcards.bank_rest.entity.Card;
import com.example.bankcards.bank_rest.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CardRepository extends JpaRepository<Card, String>
{
    @Override
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    <S extends Card> S save(S entity);

    @Override
    @Lock(LockModeType.PESSIMISTIC_READ)
    Optional<Card> findById(String s);

    Page<Card> findByOwner(User owner, Pageable pageable);

    List<Card> findByOwner_Uuid(UUID uuid);
}