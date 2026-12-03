package com.example.motel.repository;

import com.example.motel.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountIgnoreCase(String account);

    boolean existsByAccountIgnoreCase(String account);

    boolean existsByAccountIgnoreCaseAndIdNot(String account, Long id);

    Optional<Account> findByPhone(String phone);

    Optional<Account> findByEmailIgnoreCase(String email);

    boolean existsByPhone(String phone);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    long countByRole(String role);
}
