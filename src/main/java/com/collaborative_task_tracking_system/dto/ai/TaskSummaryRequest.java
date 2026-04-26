package com.collaborative_task_tracking_system.dto.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskSummaryRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 4000) String notes
) {
}

