package com.example.motel.dto.res;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AccountLookupResDto {

    private Long id;
    private String fullName;
}
