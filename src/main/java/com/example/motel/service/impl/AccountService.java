package com.example.motel.service.impl;

import com.example.motel.dto.req.AccountReqDto;
import com.example.motel.dto.res.AccountLookupResDto;
import com.example.motel.dto.res.AccountResDto;
import com.example.motel.dto.res.PageResDto;
import com.example.motel.entity.Account;
import com.example.motel.exception.AppException;
import com.example.motel.repository.AccountRepository;
import com.example.motel.repository.BugReportRepository;
import com.example.motel.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AccountService {

    private static final Set<String> ROLES = Set.of("ADMIN", "MANAGER", "CTV");

    private final AccountRepository accountRepository;
    private final BugReportRepository bugReportRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentAccountService currentAccountService;

    public List<AccountLookupResDto> lookup() {
        return accountRepository.findAll(Sort.by("fullName")).stream()
                .map(account -> AccountLookupResDto.builder()
                        .id(account.getId())
                        .fullName(account.getFullName())
                        .build())
                .toList();
    }

    public PageResDto<AccountResDto> list(Integer page, Integer size) {
        Page<Account> result = accountRepository.findAll(PageRequest.of(pageOf(page), sizeOf(size), Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResDto.<AccountResDto>builder()
                .content(result.getContent().stream().map(this::toDto).toList())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .number(result.getNumber())
                .size(result.getSize())
                .build();
    }

    @Transactional
    public AccountResDto create(AccountReqDto request) {
        String password = request.getPassword();
        if (password == null || password.isBlank()) {
            throw new AppException(400, "Vui lòng nhập Mật khẩu");
        }
        validatePassword(password);
        Account account = new Account();
        apply(account, request, true);
        return toDto(accountRepository.saveAndFlush(account));
    }

    @Transactional
    public AccountResDto update(Long id, AccountReqDto request) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AppException(404, "Không tìm thấy tài khoản"));
        String role = normalizeRole(request.getRole());
        if ("ADMIN".equals(account.getRole()) && !"ADMIN".equals(role) && accountRepository.countByRole("ADMIN") <= 1) {
            throw new AppException(409, "Phải còn ít nhất một quản trị");
        }
        String password = request.getPassword();
        if (password != null && !password.isBlank()) {
            validatePassword(password);
        }
        apply(account, request, false);
        return toDto(accountRepository.saveAndFlush(account));
    }

    @Transactional
    public void delete(Long id) {
        Account current = currentAccountService.requireAccount();
        if (id.equals(current.getId())) {
            throw new AppException(403, "Không thể xóa tài khoản đang đăng nhập");
        }
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AppException(404, "Không tìm thấy tài khoản"));
        if (bugReportRepository.existsByReporter_Id(id)) {
            throw new AppException(409, "Không thể xóa tài khoản đã có báo lỗi");
        }
        if ("ADMIN".equals(account.getRole()) && accountRepository.countByRole("ADMIN") <= 1) {
            throw new AppException(409, "Phải còn ít nhất một quản trị");
        }
        refreshTokenRepository.revokeActiveByAccountId(id, Instant.now());
        accountRepository.delete(account);
    }

    private void apply(Account account, AccountReqDto request, boolean creating) {
        String role = normalizeRole(request.getRole());
        String login = request.getAccount().trim().toLowerCase();
        boolean accountTaken = account.getId() == null
                ? accountRepository.existsByAccountIgnoreCase(login)
                : accountRepository.existsByAccountIgnoreCaseAndIdNot(login, account.getId());
        if (accountTaken) {
            throw new AppException(409, "Tài khoản đã tồn tại");
        }
        account.setFullName(request.getFullName().trim());
        account.setAccount(login);
        account.setRole(role);
        account.setPhone(blankToNull(request.getPhone()));
        account.setEmail(blankToNull(request.getEmail()));
        String password = request.getPassword();
        if (creating || (password != null && !password.isBlank())) {
            account.setPasswordHash(passwordEncoder.encode(password));
        }
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String normalizeRole(String role) {
        if (role == null || !ROLES.contains(role.trim())) {
            throw new AppException(400, "Vai trò không hợp lệ");
        }
        return role.trim();
    }

    private void validatePassword(String password) {
        if (password.length() < 6 || password.length() > 72) {
            throw new AppException(400, "Mật khẩu tối thiểu 6 ký tự");
        }
    }

    private AccountResDto toDto(Account account) {
        return AccountResDto.builder()
                .id(account.getId())
                .fullName(account.getFullName())
                .role(account.getRole())
                .account(account.getAccount())
                .phone(account.getPhone())
                .email(account.getEmail())
                .createdAt(account.getCreatedAt())
                .build();
    }

    static int pageOf(Integer page) {
        return page == null || page < 0 ? 0 : page;
    }

    static int sizeOf(Integer size) {
        if (size == null || size < 1) {
            return 10;
        }
        return Math.min(size, 100);
    }
}
