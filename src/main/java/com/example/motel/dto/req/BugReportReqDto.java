package com.example.motel.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BugReportReqDto {

    @Size(max = 150, message = "Tên CTV tối đa 150 ký tự")
    private String reporterName;

    @Size(max = 150, message = "Liên hệ tối đa 150 ký tự")
    private String contact;

    @Size(max = 100, message = "Tên nhân vật tối đa 100 ký tự")
    private String characterName;

    @Size(max = 50, message = "Server tối đa 50 ký tự")
    private String server;

    @NotBlank(message = "Vui lòng nhập Mô tả ngắn")
    @Size(max = 255, message = "Mô tả ngắn tối đa 255 ký tự")
    private String shortDescription;

    @NotBlank(message = "Vui lòng nhập Các bước tái hiện")
    private String stepsToReproduce;

    private String actualResult;

    private String expectedResult;

    private String occurredAt;

    @NotBlank(message = "Vui lòng nhập Link ảnh / video")
    private String mediaLink;
}
