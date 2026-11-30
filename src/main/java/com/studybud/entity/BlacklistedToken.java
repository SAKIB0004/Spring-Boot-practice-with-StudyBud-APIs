package com.studybud.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "blacklisted_token")
public class BlacklistedToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "jti", nullable = false, unique = true, length = 36)
    private String tokenId;

    @Column(name = "expires_at", nullable = false)
    private Long expiresAt;

    @Column(name = "created_at", nullable = false)
    private Long createdAt;

    public BlacklistedToken() {
    }

    public BlacklistedToken(String tokenId, Long expiresAt) {
        this.tokenId = tokenId;
        this.expiresAt = expiresAt;
        this.createdAt = System.currentTimeMillis();
    }

    public Long getId() {
        return id;
    }

    public String getTokenId() {
        return tokenId;
    }

    public Long getExpiresAt() {
        return expiresAt;
    }

    public Long getCreatedAt() {
        return createdAt;
    }
}