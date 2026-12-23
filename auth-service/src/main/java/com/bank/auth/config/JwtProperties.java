package com.bank.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "security.jwt")
public record JwtProperties(
        String issuer,
        long accessTtlSeconds,
        long refreshTtlDays,
        String keyId,
        String privateKeyLocation,
        String publicKeyLocation
) {}