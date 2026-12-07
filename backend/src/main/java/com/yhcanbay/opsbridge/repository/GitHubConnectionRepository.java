package com.yhcanbay.opsbridge.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.yhcanbay.opsbridge.entity.GitHubConnection;

import jakarta.persistence.LockModeType;

public interface GitHubConnectionRepository extends JpaRepository<GitHubConnection, UUID> {

    List<GitHubConnection> findAllByOrderByAccountLoginAscNameAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select connection from GitHubConnection connection where connection.id = :id")
    Optional<GitHubConnection> findForUpdateById(UUID id);
}
