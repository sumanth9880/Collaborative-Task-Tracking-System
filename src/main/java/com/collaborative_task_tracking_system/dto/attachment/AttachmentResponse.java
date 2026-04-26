package com.collaborative_task_tracking_system.dto.attachment;

import java.time.Instant;

public record AttachmentResponse(
        Long id,
        Long taskId,
        Long uploaderId,
        String uploaderName,
        String originalFileName,
        String contentType,
        long size,
        Instant uploadedAt
) {
}

