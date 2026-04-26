package com.collaborative_task_tracking_system.dto.task;

import com.collaborative_task_tracking_system.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTaskStatusRequest(
        @NotNull TaskStatus status
) {
}

