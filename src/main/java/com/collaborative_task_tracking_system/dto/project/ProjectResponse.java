package com.collaborative_task_tracking_system.dto.project;

public record ProjectResponse(
        Long id,
        String name,
        String description,
        Long ownerId,
        String ownerName
) {
}

