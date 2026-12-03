package com.example.motel.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "bug_reports")
public class BugReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_account_id", nullable = false)
    private Account reporter;

    @Column(name = "reporter_name", nullable = false, length = 150)
    private String reporterName;

    @Column(length = 600)
    private String contact;

    @Column(name = "character_name", length = 100)
    private String characterName;

    @Column(length = 50)
    private String server;

    @Column(name = "short_description", nullable = false, length = 255)
    private String shortDescription;

    @Column(name = "steps_to_reproduce", nullable = false)
    private String stepsToReproduce;

    @Column(name = "actual_result")
    private String actualResult;

    @Column(name = "expected_result")
    private String expectedResult;

    @Column(name = "occurred_at")
    private LocalDate occurredAt;

    @Column(name = "media_link", nullable = false)
    private String mediaLink;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "processed_at")
    private Instant processedAt;

    @Column(name = "processing_duration_seconds")
    private Long processingDurationSeconds;

    @Column(name = "admin_note")
    private String adminNote;

    @Column(name = "note_updated_at")
    private Instant noteUpdatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "note_updated_by")
    private Account noteUpdatedBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}
