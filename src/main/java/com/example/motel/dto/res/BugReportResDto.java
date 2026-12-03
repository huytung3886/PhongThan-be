package com.example.motel.dto.res;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class BugReportResDto {

    private Long id;
    private Long reporterAccountId;
    private String reporterName;
    private String contact;
    private String characterName;
    private String server;
    private String shortDescription;
    private String stepsToReproduce;
    private String actualResult;
    private String expectedResult;
    private String occurredAt;
    private String mediaLink;
    private String status;
    private Instant processedAt;
    private Long processingDurationSeconds;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String adminNote;

    private Instant createdAt;
    private Instant updatedAt;
}
