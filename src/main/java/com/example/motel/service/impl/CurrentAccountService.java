package com.example.motel.service.impl;

import com.example.motel.entity.Account;
import com.example.motel.exception.AppException;
import com.example.motel.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentAccountService {

    private final AccountRepository accountRepository;

    public Account requireAccount() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new AppException(401, "Phiên đăng nhập không hợp lệ");
        }
        long id;
        try {
            id = Long.parseLong(jwt.getSubject());
        } catch (NumberFormatException ex) {
            throw new AppException(401, "Phiên đăng nhập không hợp lệ");
        }
        return accountRepository.findById(id)
                .orElseThrow(() -> new AppException(401, "Phiên đăng nhập không hợp lệ"));
    }

    public boolean hasValidToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getPrincipal() instanceof Jwt;
    }
}
