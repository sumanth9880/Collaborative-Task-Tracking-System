package com.collaborative_task_tracking_system.mapper;

import com.collaborative_task_tracking_system.dto.attachment.AttachmentResponse;
import com.collaborative_task_tracking_system.dto.comment.CommentResponse;
import com.collaborative_task_tracking_system.dto.project.ProjectResponse;
import com.collaborative_task_tracking_system.dto.task.TaskResponse;
import com.collaborative_task_tracking_system.dto.user.UserResponse;
import com.collaborative_task_tracking_system.entity.AppUser;
import com.collaborative_task_tracking_system.entity.Project;
import com.collaborative_task_tracking_system.entity.Task;
import com.collaborative_task_tracking_system.entity.TaskAttachment;
import com.collaborative_task_tracking_system.entity.TaskComment;
import org.springframework.stereotype.Component;

@Component
public class ResponseMapper {

    public UserResponse toUserResponse(AppUser user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }

    public ProjectResponse toProjectResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getOwner().getId(),
                project.getOwner().getFullName()
        );
    }

    public TaskResponse toTaskResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getDueDate(),
                task.getStatus(),
                task.getProject().getId(),
                task.getProject().getName(),
                task.getCreator().getId(),
                task.getCreator().getFullName(),
                task.getAssignee() == null ? null : task.getAssignee().getId(),
                task.getAssignee() == null ? null : task.getAssignee().getFullName()
        );
    }

    public CommentResponse toCommentResponse(TaskComment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getTask().getId(),
                comment.getAuthor().getId(),
                comment.getAuthor().getFullName(),
                comment.getContent(),
                comment.getCreatedAt()
        );
    }

    public AttachmentResponse toAttachmentResponse(TaskAttachment attachment) {
        return new AttachmentResponse(
                attachment.getId(),
                attachment.getTask().getId(),
                attachment.getUploader().getId(),
                attachment.getUploader().getFullName(),
                attachment.getOriginalFileName(),
                attachment.getContentType(),
                attachment.getSize(),
                attachment.getUploadedAt()
        );
    }
}

