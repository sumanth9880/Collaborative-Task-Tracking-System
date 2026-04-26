package com.collaborative_task_tracking_system.dto.user;

import com.collaborative_task_tracking_system.entity.GlobalRole;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        GlobalRole role
) {
}

