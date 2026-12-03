package com.example.motel.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AccountReqDto {

    @NotBlank(message = "Vui lòng nhập Họ tên")
    @Size(max = 150, message = "Họ tên tối đa 150 ký tự")
    private String fullName;

    @NotBlank(message = "Vui lòng nhập Vai trò")
    private String role;

    @NotBlank(message = "Vui lòng nhập Tài khoản")
    @Pattern(
            regexp = "^[A-Za-z0-9][A-Za-z0-9._-]{2,49}$",
            message = "Tài khoản từ 3 đến 50 ký tự, bắt đầu bằng chữ hoặc số"
    )
    private String account;

    private String phone;

    private String email;

    private String password;
}
