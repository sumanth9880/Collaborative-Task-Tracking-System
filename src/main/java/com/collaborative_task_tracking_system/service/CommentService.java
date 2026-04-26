package com.collaborative_task_tracking_system.service;

import com.collaborative_task_tracking_system.dto.comment.CommentResponse;
import com.collaborative_task_tracking_system.dto.comment.CreateCommentRequest;
import com.collaborative_task_tracking_system.entity.AppUser;
import com.collaborative_task_tracking_system.entity.Task;
import com.collaborative_task_tracking_system.entity.TaskComment;
import com.collaborative_task_tracking_system.mapper.ResponseMapper;
import com.collaborative_task_tracking_system.repository.TaskCommentRepository;
import com.collaborative_task_tracking_system.security.CurrentUserService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentService {

    private final TaskService taskService;
    private final TaskCommentRepository taskCommentRepository;
    private final CurrentUserService currentUserService;
    private final ProjectAccessService projectAccessService;
    private final ResponseMapper mapper;

    public CommentService(
            TaskService taskService,
            TaskCommentRepository taskCommentRepository,
            CurrentUserService currentUserService,
            ProjectAccessService projectAccessService,
            ResponseMapper mapper
    ) {
        this.taskService = taskService;
        this.taskCommentRepository = taskCommentRepository;
        this.currentUserService = currentUserService;
        this.projectAccessService = projectAccessService;
        this.mapper = mapper;
    }

    @Transactional
    public CommentResponse addComment(Long taskId, CreateCommentRequest request) {
        AppUser actor = currentUserService.getCurrentUser();
        Task task = taskService.getTaskOrThrow(taskId);
        projectAccessService.requireProjectMember(task.getProject().getId(), actor.getId());

        TaskComment comment = new TaskComment();
        comment.setTask(task);
        comment.setAuthor(actor);
        comment.setContent(request.content().trim());

        return mapper.toCommentResponse(taskCommentRepository.save(comment));
    }

    public List<CommentResponse> listComments(Long taskId) {
        AppUser actor = currentUserService.getCurrentUser();
        Task task = taskService.getTaskOrThrow(taskId);
        projectAccessService.requireProjectMember(task.getProject().getId(), actor.getId());
        return taskCommentRepository.findByTaskIdOrderByCreatedAtAsc(taskId).stream()
                .map(mapper::toCommentResponse)
                .toList();
    }
}

