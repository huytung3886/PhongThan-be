package com.example.motel.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GridResDto {

    private long total;
    private Object content;
}
