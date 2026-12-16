
package com.marcptr.jwt.repository;

import com.marcptr.jwt.model.Token;
import com.marcptr.jwt.model.User;
import com.marcptr.jwt.model.enums.TokenType;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TokenRepository extends JpaRepository<Token, UUID> {

    Optional<Token> findByJti(String jti);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Token t WHERE t.jti = :jti")
    Optional<Token> findByJtiForUpdate(@Param("jti") String jti);

    List<Token> findAllByUserAndExpiredFalseAndRevokedFalse(User user);

    List<Token> findAllByUserIdAndTokenTypeAndExpiredFalseAndRevokedFalse(
            User user,
            TokenType tokenType);

    Optional<Token> findByToken(String token);

    List<Token> findAllByUser_IdAndTokenTypeAndExpiredFalseAndRevokedFalse(
            UUID userId,
            TokenType tokenType);
}
