package com.yhcanbay.opsbridge.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.yhcanbay.opsbridge.entity.ProjectAuditLog;

public interface ProjectAuditLogRepository extends JpaRepository<ProjectAuditLog, UUID> {
}
