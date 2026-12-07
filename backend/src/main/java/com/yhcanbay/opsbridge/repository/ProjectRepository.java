package com.yhcanbay.opsbridge.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.yhcanbay.opsbridge.entity.ProjectProfile;

import jakarta.persistence.LockModeType;

public interface ProjectRepository extends JpaRepository<ProjectProfile, UUID> {

    boolean existsByGithubConnectionId(UUID connectionId);

    List<ProjectProfile> findByGithubConnectionId(UUID connectionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select project from ProjectProfile project where project.id = :id")
    Optional<ProjectProfile> findForUpdateById(UUID id);

    @EntityGraph(attributePaths = "capabilities")
    List<ProjectProfile> findAllByOrderByNameAsc();

    @Override
    @EntityGraph(attributePaths = "capabilities")
    Optional<ProjectProfile> findById(UUID id);
}
