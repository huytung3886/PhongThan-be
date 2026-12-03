package com.example.motel.dto.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BugStatusReqDto {

    @NotBlank(message = "Trạng thái không hợp lệ")
    private String status;
}
