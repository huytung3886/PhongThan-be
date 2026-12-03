package com.example.motel.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResponseDto {

    private int code;
    private String msg;
    private Object data;

    public ResponseDto(Object data) {
        this.code = 200;
        this.msg = "Thành công";
        this.data = data;
    }
}
