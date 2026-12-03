package com.example.motel.service.impl;

import com.example.motel.dto.req.BugNoteReqDto;
import com.example.motel.dto.req.BugReportReqDto;
import com.example.motel.dto.req.BugStatusReqDto;
import com.example.motel.dto.res.BugReportResDto;
import com.example.motel.dto.res.PageResDto;
import com.example.motel.entity.Account;
import com.example.motel.entity.BugReport;
import com.example.motel.exception.AppException;
import com.example.motel.repository.BugReportRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class BugReportService {

    private static final Set<String> STATUSES = Set.of("CHUA_XU_LY", "DANG_XU_LY", "DA_XU_LY");
    private static final Pattern MEDIA_LINK = Pattern.compile("^https?://\\S+$");
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final String FORBIDDEN = "Bạn không có quyền thực hiện thao tác này";

    private final BugReportRepository bugReportRepository;
    private final CurrentAccountService currentAccountService;

    @Transactional(readOnly = true)
    public PageResDto<BugReportResDto> list(String reporterIdRaw, String statusRaw, Integer page, Integer size) {
        Long reporterId = parseReporterId(reporterIdRaw);
        String status = parseStatusFilter(statusRaw);
        boolean includeNote = currentAccountService.hasValidToken();
        Page<BugReport> result = bugReportRepository.findAll(
                specification(reporterId, status),
                PageRequest.of(AccountService.pageOf(page), AccountService.sizeOf(size), Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        return PageResDto.<BugReportResDto>builder()
                .content(result.getContent().stream().map(report -> toDto(report, includeNote)).toList())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .number(result.getNumber())
                .size(result.getSize())
                .build();
    }

    @Transactional(readOnly = true)
    public BugReportResDto get(Long id) {
        return toDto(find(id), currentAccountService.hasValidToken());
    }

    @Transactional
    public BugReportResDto create(BugReportReqDto request) {
        Account account = currentAccountService.requireAccount();
        if (!"CTV".equals(account.getRole())) {
            throw new AppException(403, FORBIDDEN);
        }
        BugReport report = new BugReport();
        report.setReporter(account);
        report.setReporterName(account.getFullName());
        report.setContact(joinContact(account.getPhone(), account.getEmail()));
        report.setStatus("CHUA_XU_LY");
        report.setCreatedAt(Instant.now());
        applyContent(report, request, false);
        return toDto(bugReportRepository.saveAndFlush(report), true);
    }

    @Transactional
    public BugReportResDto update(Long id, BugReportReqDto request) {
        Account account = currentAccountService.requireAccount();
        BugReport report = find(id);
        boolean owner = report.getReporter().getId().equals(account.getId());
        if (!"CTV".equals(account.getRole()) || !owner || !"CHUA_XU_LY".equals(report.getStatus())) {
            throw new AppException(403, FORBIDDEN);
        }
        if (request.getReporterName() == null || request.getReporterName().isBlank()) {
            throw new AppException(400, "Vui lòng nhập Tên CTV");
        }
        report.setReporterName(request.getReporterName().trim());
        report.setContact(blankToNull(request.getContact()));
        applyContent(report, request, true);
        return toDto(bugReportRepository.saveAndFlush(report), true);
    }

    @Transactional
    public BugReportResDto changeStatus(Long id, BugStatusReqDto request) {
        String status = request.getStatus() == null ? "" : request.getStatus().trim();
        if (!STATUSES.contains(status)) {
            throw new AppException(400, "Trạng thái không hợp lệ");
        }
        BugReport report = find(id);
        report.setStatus(status);
        if ("DA_XU_LY".equals(status)) {
            Instant now = Instant.now();
            report.setProcessedAt(now);
            report.setProcessingDurationSeconds(Math.max(0, now.getEpochSecond() - report.getCreatedAt().getEpochSecond()));
        } else {
            report.setProcessedAt(null);
            report.setProcessingDurationSeconds(null);
        }
        return toDto(bugReportRepository.saveAndFlush(report), true);
    }

    @Transactional
    public BugReportResDto updateNote(Long id, BugNoteReqDto request) {
        Account admin = currentAccountService.requireAccount();
        BugReport report = find(id);
        String note = request == null || request.getNote() == null ? "" : request.getNote().trim();
        if (note.isEmpty()) {
            report.setAdminNote(null);
            report.setNoteUpdatedAt(null);
            report.setNoteUpdatedBy(null);
        } else {
            report.setAdminNote(note);
            report.setNoteUpdatedAt(Instant.now());
            report.setNoteUpdatedBy(admin);
        }
        return toDto(bugReportRepository.saveAndFlush(report), true);
    }

    private void applyContent(BugReport report, BugReportReqDto request, boolean editing) {
        report.setCharacterName(blankToNull(request.getCharacterName()));
        report.setServer(blankToNull(request.getServer()));
        report.setShortDescription(request.getShortDescription().trim());
        report.setStepsToReproduce(request.getStepsToReproduce().trim());
        report.setActualResult(blankToNull(request.getActualResult()));
        report.setExpectedResult(blankToNull(request.getExpectedResult()));
        report.setOccurredAt(parseOccurredAt(request.getOccurredAt()));
        report.setMediaLink(normalizeMediaLink(request.getMediaLink()));
        if (!editing) {
            report.setAdminNote(null);
            report.setProcessedAt(null);
            report.setProcessingDurationSeconds(null);
            report.setNoteUpdatedAt(null);
            report.setNoteUpdatedBy(null);
        }
    }

    private BugReport find(Long id) {
        return bugReportRepository.findById(id)
                .orElseThrow(() -> new AppException(404, "Không tìm thấy báo lỗi"));
    }

    private Specification<BugReport> specification(Long reporterId, String status) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (reporterId != null) {
                predicates.add(cb.equal(root.get("reporter").get("id"), reporterId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private Long parseReporterId(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        if (!raw.matches("[1-9]\\d*")) {
            throw new AppException(400, "CTV không hợp lệ");
        }
        try {
            return Long.valueOf(raw);
        } catch (NumberFormatException ex) {
            throw new AppException(400, "CTV không hợp lệ");
        }
    }

    private String parseStatusFilter(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        if (!STATUSES.contains(raw.trim())) {
            throw new AppException(400, "Trạng thái không hợp lệ");
        }
        return raw.trim();
    }

    private LocalDate parseOccurredAt(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            LocalDate date = LocalDate.parse(raw.trim());
            if (date.isAfter(LocalDate.now(ZONE))) {
                throw new AppException(400, "Ngày gặp lỗi không hợp lệ");
            }
            return date;
        } catch (DateTimeParseException ex) {
            throw new AppException(400, "Ngày gặp lỗi không hợp lệ");
        }
    }

    private String normalizeMediaLink(String raw) {
        String link = raw == null ? "" : raw.trim();
        if (!MEDIA_LINK.matcher(link).matches()) {
            throw new AppException(400, "Link ảnh / video không hợp lệ");
        }
        return link;
    }

    private String joinContact(String phone, String email) {
        String left = phone == null ? "" : phone.trim();
        String right = email == null ? "" : email.trim();
        if (left.isEmpty()) {
            return right.isEmpty() ? null : right;
        }
        if (right.isEmpty()) {
            return left;
        }
        return left + " / " + right;
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String empty(String value) {
        return value == null ? "" : value;
    }

    private BugReportResDto toDto(BugReport report, boolean includeNote) {
        return BugReportResDto.builder()
                .id(report.getId())
                .reporterAccountId(report.getReporter().getId())
                .reporterName(report.getReporterName())
                .contact(empty(report.getContact()))
                .characterName(empty(report.getCharacterName()))
                .server(empty(report.getServer()))
                .shortDescription(report.getShortDescription())
                .stepsToReproduce(report.getStepsToReproduce())
                .actualResult(empty(report.getActualResult()))
                .expectedResult(empty(report.getExpectedResult()))
                .occurredAt(report.getOccurredAt() == null ? "" : report.getOccurredAt().toString())
                .mediaLink(report.getMediaLink())
                .status(report.getStatus())
                .processedAt(report.getProcessedAt())
                .processingDurationSeconds(report.getProcessingDurationSeconds())
                .adminNote(includeNote ? empty(report.getAdminNote()) : null)
                .createdAt(report.getCreatedAt())
                .updatedAt(report.getUpdatedAt())
                .build();
    }
}
