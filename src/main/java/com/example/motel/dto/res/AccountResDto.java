package com.example.motel.dto.res;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class AccountResDto {

    private Long id;
    private String fullName;
    private String role;
    private String account;
    private String phone;
    private String email;
    private Instant createdAt;
}
