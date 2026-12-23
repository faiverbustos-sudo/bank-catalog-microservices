package com.bank.auth.service;

import com.bank.auth.config.JwtProperties;
import com.bank.auth.dto.LoginRequest;
import com.bank.auth.dto.RegisterRequest;
import com.bank.auth.dto.TokenResponse;
import com.bank.auth.entity.RefreshTokenEntity;
import com.bank.auth.entity.RoleEntity;
import com.bank.auth.entity.UserEntity;
import com.bank.auth.repository.RefreshTokenRepository;
import com.bank.auth.repository.RoleRepository;
import com.bank.auth.repository.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final TokenHashService tokenHashService;
    private final JwtProperties jwtProperties;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService,
            TokenHashService tokenHashService,
            JwtProperties jwtProperties
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.tokenHashService = tokenHashService;
        this.jwtProperties = jwtProperties;
    }

    @Transactional
    public void register(RegisterRequest req) {
        String normalizedEmail = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }
        RoleEntity userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("Rol ROLE_USER no encontrado"));

        UserEntity user = new UserEntity(
                UUID.randomUUID(),
                normalizedEmail,
                passwordEncoder.encode(req.password()),
                true
        );
        user.getRoles().add(userRole);
        userRepository.save(user);
    }

    @Transactional
    public TokenResponse login(LoginRequest req) {
        UserEntity user = userRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));

        if (!user.isEnabled() || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Credenciales inválidas");
        }

        return issueSessionTokens(user);
    }

    @Transactional
    public TokenResponse refresh(String rawRefreshToken) {
        String hash = tokenHashService.sha256Hex(rawRefreshToken);
        RefreshTokenEntity current = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new BadCredentialsException("Refresh token inválido"));

        if (current.isRevoked()) {
            // Posible reuso/robo: revoca toda la familia activa del usuario
            refreshTokenRepository.revokeAllActiveByUserId(current.getUser().getId(), Instant.now());
            throw new BadCredentialsException("Refresh token revocado; sesión invalidada");
        }

        if (current.isExpired()) {
            current.revoke(null);
            refreshTokenRepository.save(current);
            throw new BadCredentialsException("Refresh token expirado");
        }

        UserEntity user = current.getUser();
        RefreshTokenEntity next = createRefreshToken(user);
        current.revoke(next.getId());
        refreshTokenRepository.save(current);

        List<String> roles = user.getRoles().stream().map(RoleEntity::getName).toList();
        String accessToken = jwtTokenService.issueAccessToken(user, roles);
        return new TokenResponse(accessToken, next.getRawForResponse(), "Bearer", jwtTokenService.accessTtlSeconds());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        String hash = tokenHashService.sha256Hex(rawRefreshToken);
        refreshTokenRepository.findByTokenHash(hash).ifPresent(token -> {
            if (!token.isRevoked()) {
                token.revoke(null);
                refreshTokenRepository.save(token);
            }
        });
    }

    private TokenResponse issueSessionTokens(UserEntity user) {
        RefreshTokenEntity refreshEntity = createRefreshToken(user);
        List<String> roles = user.getRoles().stream().map(RoleEntity::getName).toList();
        String accessToken = jwtTokenService.issueAccessToken(user, roles);
        return new TokenResponse(
                accessToken,
                refreshEntity.getRawForResponse(),
                "Bearer",
                jwtTokenService.accessTtlSeconds()
        );
    }

    private RefreshTokenEntity createRefreshToken(UserEntity user) {
        String raw = tokenHashService.generateOpaqueToken();
        String hash = tokenHashService.sha256Hex(raw);
        Instant expiresAt = Instant.now().plus(jwtProperties.refreshTtlDays(), ChronoUnit.DAYS);
        RefreshTokenEntity entity = new RefreshTokenEntity(UUID.randomUUID(), user, hash, expiresAt);
        refreshTokenRepository.save(entity);
        entity.setRawForResponse(raw);
        return entity;
    }
}