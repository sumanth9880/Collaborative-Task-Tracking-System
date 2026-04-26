package com.collaborative_task_tracking_system.dto.task;

import com.collaborative_task_tracking_system.entity.TaskStatus;
import java.time.LocalDate;

public record TaskResponse(
        Long id,
        String title,
        String description,
        LocalDate dueDate,
        TaskStatus status,
        Long projectId,
        String projectName,
        Long creatorId,
        String creatorName,
        Long assigneeId,
        String assigneeName
) {
}

