package com.example.system2.repo;

import com.example.system2.model.Card;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {

    Optional<Card> findByCardLookupHash(String cardLookupHash);

    /** Row lock so two simultaneous requests cannot corrupt a balance. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Card c where c.cardLookupHash = :hash")
    Optional<Card> findForUpdate(@Param("hash") String hash);
}
