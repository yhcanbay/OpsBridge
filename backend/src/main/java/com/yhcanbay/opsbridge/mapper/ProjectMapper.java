package com.yhcanbay.opsbridge.mapper;

import java.net.URI;

import org.springframework.stereotype.Component;

import com.yhcanbay.opsbridge.dto.request.ProjectRequest;
import com.yhcanbay.opsbridge.dto.response.ProjectResponse;
import com.yhcanbay.opsbridge.entity.ProjectProfile;

@Component
public class ProjectMapper {

    public ProjectProfile createEntity(ProjectRequest request) {
        ProjectProfile project = new ProjectProfile();
        updateEntity(request, project);
        return project;
    }

    public void updateEntity(ProjectRequest request, ProjectProfile project) {
        updateOperationalFields(request, project);
        project.setRepositoryUrl(request.getRepositoryUrl().trim());
        project.setGithubConnectionId(request.getGithubConnectionId());
        project.setJenkinsBaseUrlRef(normalizeOptionalText(request.getJenkinsBaseUrlRef()));
        project.setHealthUrl(normalizeOptionalText(request.getHealthUrl()));
    }

    public void updateOperationalFields(ProjectRequest request, ProjectProfile project) {
        project.setName(request.getName().trim());
        project.setEnvironment(request.getEnvironment().trim());
        project.setJenkinsJobPath(normalizeOptionalText(request.getJenkinsJobPath()));
        project.setContainerLabelSelector(normalizeOptionalText(request.getContainerLabelSelector()));
        project.setCapabilities(request.getCapabilities());
        project.setEnabled(request.getEnabled());
    }

    public ProjectResponse toDto(ProjectProfile project) {
        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .repositoryUrl(project.getRepositoryUrl())
                .githubConnectionId(project.getGithubConnectionId())
                .environment(project.getEnvironment())
                .jenkinsBaseUrlRef(project.getJenkinsBaseUrlRef())
                .jenkinsJobPath(project.getJenkinsJobPath())
                .containerLabelSelector(project.getContainerLabelSelector())
                .healthUrl(project.getHealthUrl())
                .capabilities(project.getCapabilities())
                .enabled(project.isEnabled())
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }

    public ProjectResponse toLimitedDto(ProjectProfile project) {
        ProjectResponse projectDto = toDto(project);
        projectDto.setRepositoryUrl(toSafeUrl(projectDto.getRepositoryUrl()));
        projectDto.setJenkinsBaseUrlRef(toSafeUrl(projectDto.getJenkinsBaseUrlRef()));
        projectDto.setHealthUrl(toSafeUrl(projectDto.getHealthUrl()));
        return projectDto;
    }

    public String toSafeUrl(String value) {
        if (value == null || value.equals("local-jenkins")) {
            return value;
        }
        try {
            URI uri = URI.create(value);
            if (uri.getHost() == null || uri.getUserInfo() != null) {
                return "[gizlendi]";
            }
            // URL sorguları ve fragment'lar erişim bilgisi içerebilir.
            return value.split("[?#]", 2)[0];
        } catch (IllegalArgumentException exception) {
            return "[gizlendi]";
        }
    }

    public String normalizeOptionalText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}
