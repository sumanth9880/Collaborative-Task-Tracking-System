package com.collaborative_task_tracking_system.service;

import com.collaborative_task_tracking_system.dto.task.CreateTaskRequest;
import com.collaborative_task_tracking_system.dto.task.TaskResponse;
import com.collaborative_task_tracking_system.dto.task.UpdateTaskRequest;
import com.collaborative_task_tracking_system.dto.task.UpdateTaskStatusRequest;
import com.collaborative_task_tracking_system.entity.AppUser;
import com.collaborative_task_tracking_system.entity.Task;
import com.collaborative_task_tracking_system.entity.TaskStatus;
import com.collaborative_task_tracking_system.exception.ResourceNotFoundException;
import com.collaborative_task_tracking_system.mapper.ResponseMapper;
import com.collaborative_task_tracking_system.repository.ProjectMemberRepository;
import com.collaborative_task_tracking_system.repository.TaskRepository;
import com.collaborative_task_tracking_system.repository.TaskSpecifications;
import com.collaborative_task_tracking_system.repository.UserRepository;
import com.collaborative_task_tracking_system.security.CurrentUserService;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final ProjectAccessService projectAccessService;
    private final ProjectMemberRepository projectMemberRepository;
    private final ResponseMapper mapper;

    public TaskService(
            TaskRepository taskRepository,
            UserRepository userRepository,
            CurrentUserService currentUserService,
            ProjectAccessService projectAccessService,
            ProjectMemberRepository projectMemberRepository,
            ResponseMapper mapper
    ) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.projectAccessService = projectAccessService;
        this.projectMemberRepository = projectMemberRepository;
        this.mapper = mapper;
    }

    @Transactional
    public TaskResponse create(CreateTaskRequest request) {
        AppUser actor = currentUserService.getCurrentUser();
        projectAccessService.requireProjectMember(request.projectId(), actor.getId());

        Task task = new Task();
        task.setProject(projectAccessService.getProjectOrThrow(request.projectId()));
        task.setCreator(actor);
        task.setTitle(request.title().trim());
        task.setDescription(request.description().trim());
        task.setDueDate(request.dueDate());
        task.setStatus(TaskStatus.OPEN);

        if (request.assigneeId() != null) {
            ensureMember(request.projectId(), request.assigneeId());
            AppUser assignee = userRepository.findById(request.assigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));
            task.setAssignee(assignee);
        }

        return mapper.toTaskResponse(taskRepository.save(task));
    }

    public TaskResponse getById(Long taskId) {
        AppUser actor = currentUserService.getCurrentUser();
        Task task = getTaskOrThrow(taskId);
        projectAccessService.requireProjectMember(task.getProject().getId(), actor.getId());
        return mapper.toTaskResponse(task);
    }

    public Page<TaskResponse> search(
            Long projectId,
            Long assigneeId,
            TaskStatus status,
            String q,
            int page,
            int size,
            String sort
    ) {
        AppUser actor = currentUserService.getCurrentUser();
        Sort sorting = parseSort(sort);
        Pageable pageable = PageRequest.of(page, size, sorting);
        List<Long> allowedProjectIds = projectMemberRepository.findProjectIdsByUserId(actor.getId());
        if (allowedProjectIds.isEmpty()) {
            return Page.empty(pageable);
        }

        Specification<Task> spec = Specification.where(TaskSpecifications.byProjectIds(allowedProjectIds))
                .and(TaskSpecifications.byProject(projectId))
                .and(TaskSpecifications.byAssignee(assigneeId))
                .and(TaskSpecifications.byStatus(status))
                .and(TaskSpecifications.bySearch(q));

        Page<Task> tasks = taskRepository.findAll(spec, pageable);

        return tasks.map(mapper::toTaskResponse);
    }

    @Transactional
    public TaskResponse update(Long taskId, UpdateTaskRequest request) {
        AppUser actor = currentUserService.getCurrentUser();
        Task task = getTaskOrThrow(taskId);
        projectAccessService.requireProjectMember(task.getProject().getId(), actor.getId());
        task.setTitle(request.title().trim());
        task.setDescription(request.description().trim());
        task.setDueDate(request.dueDate());
        return mapper.toTaskResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateStatus(Long taskId, UpdateTaskStatusRequest request) {
        AppUser actor = currentUserService.getCurrentUser();
        Task task = getTaskOrThrow(taskId);
        projectAccessService.requireProjectMember(task.getProject().getId(), actor.getId());
        task.setStatus(request.status());
        return mapper.toTaskResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse assign(Long taskId, Long assigneeId) {
        AppUser actor = currentUserService.getCurrentUser();
        Task task = getTaskOrThrow(taskId);
        Long projectId = task.getProject().getId();
        projectAccessService.requireProjectMember(projectId, actor.getId());
        ensureMember(projectId, assigneeId);

        AppUser assignee = userRepository.findById(assigneeId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));
        task.setAssignee(assignee);
        return mapper.toTaskResponse(taskRepository.save(task));
    }

    @Transactional
    public void delete(Long taskId) {
        AppUser actor = currentUserService.getCurrentUser();
        Task task = getTaskOrThrow(taskId);
        projectAccessService.requireProjectMember(task.getProject().getId(), actor.getId());
        taskRepository.delete(task);
    }

    public Task getTaskOrThrow(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
    }

    private void ensureMember(Long projectId, Long userId) {
        if (!projectMemberRepository.existsByProjectIdAndUserId(projectId, userId)) {
            throw new ResourceNotFoundException("User is not a member of this project");
        }
    }

    private Sort parseSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return Sort.by(Sort.Direction.ASC, "dueDate");
        }
        String[] parts = sort.split(",");
        String field = parts[0];
        Sort.Direction direction = parts.length > 1 && "desc".equalsIgnoreCase(parts[1])
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        List<String> allowed = List.of("dueDate", "createdAt", "status", "title");
        if (!allowed.contains(field)) {
            field = "dueDate";
        }
        return Sort.by(direction, field);
    }
}


