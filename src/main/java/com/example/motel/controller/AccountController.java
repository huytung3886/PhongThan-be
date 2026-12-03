package com.example.motel.controller;

import com.example.motel.dto.req.AccountReqDto;
import com.example.motel.dto.res.ResponseDto;
import com.example.motel.service.impl.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @GetMapping("/lookup")
    public ResponseEntity<ResponseDto> lookup() {
        return ResponseEntity.ok(new ResponseDto(accountService.lookup()));
    }

    @GetMapping
    public ResponseEntity<ResponseDto> list(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return ResponseEntity.ok(new ResponseDto(accountService.list(page, size)));
    }

    @PostMapping
    public ResponseEntity<ResponseDto> create(@Valid @RequestBody AccountReqDto request) {
        return ResponseEntity.ok(new ResponseDto(accountService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseDto> update(@PathVariable Long id, @Valid @RequestBody AccountReqDto request) {
        return ResponseEntity.ok(new ResponseDto(accountService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseDto> delete(@PathVariable Long id) {
        accountService.delete(id);
        return ResponseEntity.ok(new ResponseDto(null));
    }
}
