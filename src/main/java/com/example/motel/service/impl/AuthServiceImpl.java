package com.example.motel.service.impl;

import com.example.motel.dto.req.LoginReqDto;
import com.example.motel.dto.req.RefreshTokenReqDto;
import com.example.motel.dto.res.ResponseDto;
import com.example.motel.dto.res.TokenResDto;
import com.example.motel.dto.user.CurrentUserDto;
import com.example.motel.entity.Account;
import com.example.motel.entity.RefreshToken;
import com.example.motel.exception.AppException;
import com.example.motel.repository.AccountRepository;
import com.example.motel.repository.RefreshTokenRepository;
import com.example.motel.service.AuthService;
import com.example.motel.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String LOGIN_FAILED = "Tài khoản hoặc mật khẩu không đúng";
    private static final String SESSION_INVALID = "Phiên đăng nhập không hợp lệ";

    private final AccountRepository accountRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CurrentAccountService currentAccountService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${jwt.access-token-validity}")
    private long accessTokenValidity;

    @Value("${jwt.refresh-token-validity}")
    private long refreshTokenValidity;

    @Override
    @Transactional
    public ResponseDto login(LoginReqDto request) {
        String username = request.getUsername() == null ? "" : request.getUsername().trim();
        Account account = accountRepository.findByAccountIgnoreCase(username)
                .orElseThrow(() -> new AppException(401, LOGIN_FAILED));
        if (!passwordEncoder.matches(request.getPassword(), account.getPasswordHash())) {
            throw new AppException(401, LOGIN_FAILED);
        }
        return new ResponseDto(issueTokens(account));
    }

    @Override
    @Transactional
    public ResponseDto refresh(RefreshTokenReqDto request) {
        String raw = request.getRefreshToken();
        if (raw == null || raw.isBlank()) {
            throw new AppException(401, SESSION_INVALID);
        }
        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash(raw))
                .orElseThrow(() -> new AppException(401, SESSION_INVALID));
        if (stored.getRevokedAt() != null || stored.getExpiresAt().isBefore(Instant.now())) {
            throw new AppException(401, SESSION_INVALID);
        }
        stored.setRevokedAt(Instant.now());
        refreshTokenRepository.save(stored);
        return new ResponseDto(issueTokens(stored.getAccount()));
    }

    @Override
    @Transactional
    public ResponseDto logout(RefreshTokenReqDto request) {
        Account account = currentAccountService.requireAccount();
        String raw = request == null ? null : request.getRefreshToken();
        if (raw != null && !raw.isBlank()) {
            refreshTokenRepository.findByTokenHash(hash(raw)).ifPresent(stored -> {
                if (stored.getRevokedAt() == null && stored.getAccount().getId().equals(account.getId())) {
                    stored.setRevokedAt(Instant.now());
                    refreshTokenRepository.save(stored);
                }
            });
        }
        return new ResponseDto(null);
    }

    @Override
    public ResponseDto me() {
        return new ResponseDto(toUser(currentAccountService.requireAccount()));
    }

    private TokenResDto issueTokens(Account account) {
        String refresh = newRefreshToken();
        RefreshToken stored = new RefreshToken();
        stored.setAccount(account);
        stored.setTokenHash(hash(refresh));
        stored.setExpiresAt(Instant.now().plusSeconds(refreshTokenValidity));
        stored.setCreatedAt(Instant.now());
        refreshTokenRepository.save(stored);

        return TokenResDto.builder()
                .accessToken(jwtService.generateAccessToken(account))
                .refreshToken(refresh)
                .tokenType("Bearer")
                .expiresIn(accessTokenValidity)
                .user(toUser(account))
                .build();
    }

    private CurrentUserDto toUser(Account account) {
        return CurrentUserDto.builder()
                .id(account.getId())
                .username(account.getAccount())
                .fullName(account.getFullName())
                .role(account.getRole())
                .phone(account.getPhone())
                .email(account.getEmail())
                .build();
    }

    private String newRefreshToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String raw) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
