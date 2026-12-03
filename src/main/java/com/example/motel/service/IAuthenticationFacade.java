package com.example.motel.service;

import org.springframework.security.core.Authentication;
import com.example.motel.dto.user.CurrentUserDto;

public interface IAuthenticationFacade {

    Authentication getAuthentication();

    CurrentUserDto getCurrentUser();
}
