package com.studybud.repository;

import com.studybud.entity.BlacklistedToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BlacklistedTokenRepository
        extends JpaRepository<BlacklistedToken, Long> {

    Optional<BlacklistedToken> findByTokenId(String tokenId);

    boolean existsByTokenId(String tokenId);

    void deleteByExpiresAtBefore(Long timestamp);
}