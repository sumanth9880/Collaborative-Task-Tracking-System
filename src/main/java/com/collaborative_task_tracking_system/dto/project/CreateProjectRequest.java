package com.collaborative_task_tracking_system.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateProjectRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(max = 2000) String description
) {
}

