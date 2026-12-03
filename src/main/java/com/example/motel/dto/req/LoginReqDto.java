package com.example.motel.dto.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginReqDto {

    @NotBlank(message = "Vui lòng nhập Tài khoản")
    private String username;

    @NotBlank(message = "Mật khẩu không được để trống")
    private String password;
}
