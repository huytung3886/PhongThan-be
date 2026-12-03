package com.example.motel.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CurrentUserDto {

    private Long id;
    private String username;
    private String fullName;
    private String role;
    private String phone;
    private String email;
}
