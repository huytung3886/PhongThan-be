package com.example.motel.controller;

import com.example.motel.dto.req.LoginReqDto;
import com.example.motel.dto.req.RefreshTokenReqDto;
import com.example.motel.dto.res.ResponseDto;
import com.example.motel.exception.NewConstraintsException;
import com.example.motel.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ResponseDto> login(@Valid @RequestBody LoginReqDto request) throws NewConstraintsException {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ResponseDto> refresh(@Valid @RequestBody RefreshTokenReqDto request)
            throws NewConstraintsException {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<ResponseDto> logout(@RequestBody(required = false) RefreshTokenReqDto request) {
        return ResponseEntity.ok(authService.logout(request));
    }

    @GetMapping("/me")
    public ResponseEntity<ResponseDto> me() {
        return ResponseEntity.ok(authService.me());
    }
}
