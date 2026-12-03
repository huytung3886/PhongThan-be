package com.example.motel.config;

import com.example.motel.entity.Account;
import com.example.motel.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AccountSeedRunner implements ApplicationRunner {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (accountRepository.count() > 0) {
            return;
        }
        String hash = passwordEncoder.encode("123456");
        save("Nguyễn Minh", "minh", "ADMIN", "0901234567", "minh.admin@fs.vn", hash);
        save("Trần Hằng", "hang", "MANAGER", "0912345678", "hang.ql@fs.vn", hash);
        save("Lê Tuấn", "tuan", "CTV", "0988111222", "tuan.ctv@gmail.com", hash);
        save("Phạm Lan Anh", "lananh", "CTV", "0977000111", "lananh.fs@gmail.com", hash);
    }

    private void save(String fullName, String login, String role, String phone, String email, String hash) {
        Account account = new Account();
        account.setFullName(fullName);
        account.setAccount(login);
        account.setRole(role);
        account.setPhone(phone);
        account.setEmail(email);
        account.setPasswordHash(hash);
        accountRepository.save(account);
    }
}
