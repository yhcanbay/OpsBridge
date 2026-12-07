package com.yhcanbay.opsbridge.entity;

import java.time.Instant;
import java.util.UUID;

import com.yhcanbay.opsbridge.enums.ProjectAuditAction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "project_audit_logs")
@Getter
@Setter
@NoArgsConstructor
public class ProjectAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Profil silindikten sonra da geçmiş aynı proje kimliğiyle sorgulanabilir.
    @Column(nullable = false)
    private UUID projectId;

    @Column(nullable = false, length = 80)
    private String projectName;

    @Column(nullable = false, columnDefinition = "text")
    private String actorUsername;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProjectAuditAction action;

    @Column(nullable = false, columnDefinition = "text")
    private String changes;

    @Column(nullable = false)
    private Instant occurredAt;
}
