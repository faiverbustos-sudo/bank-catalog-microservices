package com.bank.auth.service;

import com.bank.auth.config.JwtProperties;
import com.bank.auth.config.PemKeyLoader;
import com.bank.auth.entity.UserEntity;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class JwtTokenService {

    private final RSAKey rsaKey;
    private final JwtProperties props;

    public JwtTokenService(JwtProperties props, PemKeyLoader keyLoader) {
        this.props = props;
        this.rsaKey = keyLoader.loadRsaKey(props.privateKeyLocation(), props.publicKeyLocation(), props.keyId());
    }

    public String issueAccessToken(UserEntity user, List<String> roles) {
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(props.issuer())
                .subject(user.getId().toString())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(props.accessTtlSeconds())))
                .jwtID(UUID.randomUUID().toString())
                .claim("email", user.getEmail())
                .claim("roles", roles)
                .build();

        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256)
                .keyID(rsaKey.getKeyID())
                .type(JOSEObjectType.JWT)
                .build();

        try {
            SignedJWT jwt = new SignedJWT(header, claims);
            jwt.sign(new RSASSASigner(rsaKey.toPrivateKey()));
            return jwt.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException("Error firmando JWT RS256", e);
        }
    }

    public Map<String, Object> jwksJson() {
        return new JWKSet(rsaKey.toPublicJWK()).toJSONObject();
    }

    public long accessTtlSeconds() {
        return props.accessTtlSeconds();
    }
}