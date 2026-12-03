package com.example.motel.dto.res;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class PageResDto<T> {

    private List<T> content;
    private long totalElements;
    private int totalPages;
    private int number;
    private int size;
}
