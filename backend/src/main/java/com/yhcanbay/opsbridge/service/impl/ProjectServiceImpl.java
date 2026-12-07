package com.yhcanbay.opsbridge.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.yhcanbay.opsbridge.dto.request.ProjectRequest;
import com.yhcanbay.opsbridge.dto.response.ProjectResponse;
import com.yhcanbay.opsbridge.entity.ProjectProfile;
import com.yhcanbay.opsbridge.enums.ProjectAuditAction;
import com.yhcanbay.opsbridge.exception.ProjectNotFoundException;
import com.yhcanbay.opsbridge.mapper.ProjectMapper;
import com.yhcanbay.opsbridge.repository.ProjectRepository;
import com.yhcanbay.opsbridge.service.IGitService;
import com.yhcanbay.opsbridge.service.IProjectService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjectServiceImpl implements IProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;
    private final IGitService gitService;
    private final ProjectAuditService projectAuditService;

    @Override
    public List<ProjectResponse> getAllProjects() {
        List<ProjectProfile> projectList = projectRepository.findAllByOrderByNameAsc();
        List<ProjectResponse> dtoList = new ArrayList<>();
        boolean admin = isAdmin();

        for (ProjectProfile project : projectList) {
            ProjectResponse dtoProject = admin ? projectMapper.toDto(project) : projectMapper.toLimitedDto(project);
            dtoList.add(dtoProject);
        }

        return dtoList;
    }

    @Override
    public ProjectResponse getProjectById(UUID projectId) {
        ProjectProfile project = findProjectById(projectId);
        return isAdmin() ? projectMapper.toDto(project) : projectMapper.toLimitedDto(project);
    }

    @Override
    @Transactional
    public ProjectResponse saveProject(ProjectRequest projectRequest) {
        if (projectRequest.getGithubConnectionId() != null) {
            gitService.validateRepositoryAccess(
                    projectRequest.getRepositoryUrl().trim(), projectRequest.getGithubConnectionId());
        }
        ProjectProfile project = projectMapper.createEntity(projectRequest);
        ProjectProfile savedProject = projectRepository.saveAndFlush(project);
        ProjectResponse response = projectMapper.toDto(savedProject);
        projectAuditService.recordProfileChange(ProjectAuditAction.PROJECT_CREATED, null, response);
        return response;
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(UUID projectId, ProjectRequest projectRequest) {
        ProjectProfile project = findProjectForUpdate(projectId);
        boolean admin = isAdmin();
        ProjectResponse before = projectMapper.toDto(project);
        if (admin) {
            boolean repositoryChanged = !Objects.equals(before.getRepositoryUrl(), projectRequest.getRepositoryUrl().trim());
            boolean connectionChanged = !Objects.equals(before.getGithubConnectionId(), projectRequest.getGithubConnectionId());
            if (projectRequest.getGithubConnectionId() != null && (repositoryChanged || connectionChanged)) {
                gitService.validateRepositoryAccess(
                        projectRequest.getRepositoryUrl().trim(), projectRequest.getGithubConnectionId());
            }
            projectMapper.updateEntity(projectRequest, project);
        } else {
            checkOperatorFields(projectRequest, projectMapper.toLimitedDto(project));
            projectMapper.updateOperationalFields(projectRequest, project);
        }

        // updatedAt, yanıt oluşturulmadan önce veritabanına yazılırken yenilenir.
        ProjectProfile updatedProject = projectRepository.saveAndFlush(project);
        ProjectResponse response = projectMapper.toDto(updatedProject);
        projectAuditService.recordProfileChange(ProjectAuditAction.PROJECT_UPDATED, before, response);
        return admin ? response : projectMapper.toLimitedDto(updatedProject);
    }

    @Override
    @Transactional
    public void deleteProject(UUID projectId) {
        ProjectProfile project = findProjectForUpdate(projectId);
        ProjectResponse before = projectMapper.toDto(project);
        projectRepository.delete(project);
        projectAuditService.recordProfileChange(ProjectAuditAction.PROJECT_DELETED, before, null);
    }

    private ProjectProfile findProjectForUpdate(UUID projectId) {
        return projectRepository.findForUpdateById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
    }

    private void checkOperatorFields(ProjectRequest request, ProjectResponse visibleProject) {
        if (!Objects.equals(visibleProject.getRepositoryUrl(), request.getRepositoryUrl().trim())
                || !Objects.equals(visibleProject.getGithubConnectionId(), request.getGithubConnectionId())
                || !Objects.equals(visibleProject.getJenkinsBaseUrlRef(),
                        projectMapper.normalizeOptionalText(request.getJenkinsBaseUrlRef()))
                || !Objects.equals(visibleProject.getHealthUrl(), projectMapper.normalizeOptionalText(request.getHealthUrl()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Depo veya bağlantı adreslerini ve GitHub hesabını yalnızca yönetici değiştirebilir.");
        }
    }

    private boolean isAdmin() {
        Authentication actor = SecurityContextHolder.getContext().getAuthentication();
        return actor != null && actor.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    private ProjectProfile findProjectById(UUID projectId) {
        Optional<ProjectProfile> optionalProject = projectRepository.findById(projectId);

        if (optionalProject.isEmpty()) {
            throw new ProjectNotFoundException(projectId);
        }

        return optionalProject.get();
    }
}
