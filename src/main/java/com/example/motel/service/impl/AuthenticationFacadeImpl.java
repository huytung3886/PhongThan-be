package com.example.motel.service.impl;

import com.example.motel.constant.Constant;
import com.example.motel.dto.user.CurrentUserDto;
import com.example.motel.service.IAuthenticationFacade;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationFacadeImpl implements IAuthenticationFacade {

    @Override
    public Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    @Override
    public CurrentUserDto getCurrentUser() {
        Authentication authentication = getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt principal)) {
            throw new IllegalStateException("Chưa đăng nhập");
        }
        return CurrentUserDto.builder()
                .id(Long.valueOf(principal.getSubject()))
                .username(principal.getClaimAsString(Constant.TOKEN.USERNAME_CLAIM))
                .fullName(StringUtils.defaultIfBlank(principal.getClaimAsString(Constant.TOKEN.FULL_NAME_CLAIM), null))
                .role(principal.getClaimAsString(Constant.TOKEN.ROLE_CLAIM))
                .build();
    }
}
