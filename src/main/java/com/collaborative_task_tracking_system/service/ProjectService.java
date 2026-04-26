package com.collaborative_task_tracking_system.service;

import com.collaborative_task_tracking_system.dto.project.CreateProjectRequest;
import com.collaborative_task_tracking_system.dto.project.ProjectResponse;
import com.collaborative_task_tracking_system.entity.AppUser;
import com.collaborative_task_tracking_system.entity.Project;
import com.collaborative_task_tracking_system.entity.ProjectMember;
import com.collaborative_task_tracking_system.entity.ProjectRole;
import com.collaborative_task_tracking_system.exception.ResourceNotFoundException;
import com.collaborative_task_tracking_system.mapper.ResponseMapper;
import com.collaborative_task_tracking_system.repository.ProjectMemberRepository;
import com.collaborative_task_tracking_system.repository.ProjectRepository;
import com.collaborative_task_tracking_system.repository.UserRepository;
import com.collaborative_task_tracking_system.security.CurrentUserService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final ProjectAccessService projectAccessService;
    private final ResponseMapper mapper;

    public ProjectService(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            UserRepository userRepository,
            CurrentUserService currentUserService,
            ProjectAccessService projectAccessService,
            ResponseMapper mapper
    ) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.projectAccessService = projectAccessService;
        this.mapper = mapper;
    }

    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        AppUser user = currentUserService.getCurrentUser();

        Project project = new Project();
        project.setName(request.name().trim());
        project.setDescription(request.description().trim());
        project.setOwner(user);
        Project savedProject = projectRepository.save(project);

        ProjectMember member = new ProjectMember();
        member.setProject(savedProject);
        member.setUser(user);
        member.setRole(ProjectRole.OWNER);
        projectMemberRepository.save(member);

        return mapper.toProjectResponse(savedProject);
    }

    public List<ProjectResponse> myProjects() {
        Long userId = currentUserService.getCurrentUser().getId();
        return projectMemberRepository.findByUserId(userId).stream()
                .map(ProjectMember::getProject)
                .map(mapper::toProjectResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProjectResponse addMember(Long projectId, Long userId) {
        AppUser actor = currentUserService.getCurrentUser();
        Project project = projectAccessService.getProjectOrThrow(projectId);
        projectAccessService.requireProjectOwner(project, actor);

        if (!projectMemberRepository.existsByProjectIdAndUserId(projectId, userId)) {
            AppUser user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            ProjectMember member = new ProjectMember();
            member.setProject(project);
            member.setUser(user);
            member.setRole(ProjectRole.MEMBER);
            projectMemberRepository.save(member);
        }

        return mapper.toProjectResponse(project);
    }
}

