package com.collaborative_task_tracking_system.repository;

import com.collaborative_task_tracking_system.entity.Project;
import com.collaborative_task_tracking_system.entity.ProjectMember;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {
    boolean existsByProjectIdAndUserId(Long projectId, Long userId);
    Optional<ProjectMember> findByProjectIdAndUserId(Long projectId, Long userId);
    List<ProjectMember> findByUserId(Long userId);
    List<ProjectMember> findByProjectId(Long projectId);
    void deleteByProjectAndUserId(Project project, Long userId);

    @Query("select pm.project.id from ProjectMember pm where pm.user.id = :userId")
    List<Long> findProjectIdsByUserId(Long userId);
}


