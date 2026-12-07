package com.yhcanbay.opsbridge.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.yhcanbay.opsbridge.entity.UserAccount;

public interface UserAccountRepository extends JpaRepository<UserAccount, String> {

    List<UserAccount> findAllByOrderByUsernameAsc();
}
