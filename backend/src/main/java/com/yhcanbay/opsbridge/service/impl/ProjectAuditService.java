package com.yhcanbay.opsbridge.service.impl;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;
import java.util.UUID;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.yhcanbay.opsbridge.dto.response.ProjectResponse;
import com.yhcanbay.opsbridge.entity.ProjectAuditLog;
import com.yhcanbay.opsbridge.enums.ProjectAuditAction;
import com.yhcanbay.opsbridge.mapper.ProjectMapper;
import com.yhcanbay.opsbridge.repository.ProjectAuditLogRepository;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class ProjectAuditService {

    private final ProjectAuditLogRepository auditRepository;
    private final ProjectMapper projectMapper;
    private final ObjectMapper objectMapper;

    public void recordProfileChange(ProjectAuditAction action, ProjectResponse before, ProjectResponse after) {
        ProjectResponse project = after != null ? after : before;
        Map<String, Object> beforeFields = toAuditFields(before);
        Map<String, Object> afterFields = toAuditFields(after);
        Map<String, Object> changes = new LinkedHashMap<>();

        Map<String, Object> projectFields = after != null ? afterFields : beforeFields;
        for (String field : projectFields.keySet()) {
            Object oldValue = beforeFields.get(field);
            Object newValue = afterFields.get(field);
            if (!Objects.equals(oldValue, newValue)) {
                changes.put(field, fieldChange(field, oldValue, newValue));
            }
        }

        recordChange(project.getId(), project.getName(), action, changes);
    }

    public void recordChange(UUID projectId, String projectName, ProjectAuditAction action,
            Map<String, Object> changes) {
        if (changes.isEmpty()) {
            return;
        }
        Authentication actor = SecurityContextHolder.getContext().getAuthentication();
        if (actor == null || !actor.isAuthenticated() || actor instanceof AnonymousAuthenticationToken) {
            throw new IllegalStateException("Proje değişikliğini yapan kullanıcı bulunamadı.");
        }
        ProjectAuditLog log = new ProjectAuditLog();
        log.setProjectId(projectId);
        log.setProjectName(projectName);
        log.setActorUsername(actor.getName());
        log.setAction(action);
        log.setChanges(objectMapper.writeValueAsString(changes));
        log.setOccurredAt(Instant.now());
        auditRepository.save(log);
    }

    private Map<String, Object> toAuditFields(ProjectResponse project) {
        Map<String, Object> fields = new LinkedHashMap<>();
        if (project == null) {
            return fields;
        }
        fields.put("name", project.getName());
        fields.put("repositoryUrl", project.getRepositoryUrl());
        fields.put("githubConnectionId", project.getGithubConnectionId());
        fields.put("environment", project.getEnvironment());
        fields.put("jenkinsBaseUrlRef", project.getJenkinsBaseUrlRef());
        fields.put("jenkinsJobPath", project.getJenkinsJobPath());
        fields.put("containerLabelSelector", project.getContainerLabelSelector());
        fields.put("healthUrl", project.getHealthUrl());
        fields.put("capabilities", new TreeSet<>(project.getCapabilities()));
        fields.put("enabled", project.isEnabled());
        return fields;
    }

    private Map<String, Object> fieldChange(String field, Object before, Object after) {
        if (field.equals("repositoryUrl") || field.equals("healthUrl") || field.equals("jenkinsBaseUrlRef")) {
            before = projectMapper.toSafeUrl((String) before);
            after = projectMapper.toSafeUrl((String) after);
        }
        Map<String, Object> change = new LinkedHashMap<>();
        change.put("before", before);
        change.put("after", after);
        return change;
    }
}
