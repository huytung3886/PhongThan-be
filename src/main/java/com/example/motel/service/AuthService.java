package com.example.motel.service;

import com.example.motel.dto.req.LoginReqDto;
import com.example.motel.dto.req.RefreshTokenReqDto;
import com.example.motel.dto.res.ResponseDto;
import com.example.motel.exception.NewConstraintsException;

public interface AuthService {

    ResponseDto login(LoginReqDto request) throws NewConstraintsException;

    ResponseDto refresh(RefreshTokenReqDto request) throws NewConstraintsException;

    ResponseDto logout(RefreshTokenReqDto request);

    ResponseDto me();
}
