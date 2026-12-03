package com.example.motel.dto.res;

import com.example.motel.dto.user.CurrentUserDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenResDto {

    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private long expiresIn;
    private CurrentUserDto user;
}
