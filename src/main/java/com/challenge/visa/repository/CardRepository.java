package com.challenge.visa.repository;

import com.challenge.visa.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, String> {

    Optional<Card> findByPanHash(String panHash);
}
