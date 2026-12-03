package com.example.motel.controller;

import com.example.motel.dto.req.BugNoteReqDto;
import com.example.motel.dto.req.BugReportReqDto;
import com.example.motel.dto.req.BugStatusReqDto;
import com.example.motel.dto.res.ResponseDto;
import com.example.motel.service.impl.BugReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bug-reports")
@RequiredArgsConstructor
public class BugReportController {

    private final BugReportService bugReportService;

    @GetMapping
    public ResponseEntity<ResponseDto> list(
            @RequestParam(required = false) String reporterId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return ResponseEntity.ok(new ResponseDto(bugReportService.list(reporterId, status, page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(new ResponseDto(bugReportService.get(id)));
    }

    @PostMapping
    public ResponseEntity<ResponseDto> create(@Valid @RequestBody BugReportReqDto request) {
        return ResponseEntity.ok(new ResponseDto(bugReportService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseDto> update(@PathVariable Long id, @Valid @RequestBody BugReportReqDto request) {
        return ResponseEntity.ok(new ResponseDto(bugReportService.update(id, request)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ResponseDto> changeStatus(@PathVariable Long id, @Valid @RequestBody BugStatusReqDto request) {
        return ResponseEntity.ok(new ResponseDto(bugReportService.changeStatus(id, request)));
    }

    @PutMapping("/{id}/note")
    public ResponseEntity<ResponseDto> updateNote(@PathVariable Long id, @RequestBody(required = false) BugNoteReqDto request) {
        return ResponseEntity.ok(new ResponseDto(bugReportService.updateNote(id, request)));
    }
}
