package com.example.motel.service;

import com.example.motel.entity.Account;
import org.springframework.security.oauth2.jwt.Jwt;

public interface JwtService {

    String generateAccessToken(Account account);

    Jwt decode(String token);
}
