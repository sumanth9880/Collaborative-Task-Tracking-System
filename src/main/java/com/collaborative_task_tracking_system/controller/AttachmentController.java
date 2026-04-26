package com.collaborative_task_tracking_system.controller;

import com.collaborative_task_tracking_system.dto.attachment.AttachmentResponse;
import com.collaborative_task_tracking_system.service.AttachmentService;
import java.io.IOException;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class AttachmentController {

    private final AttachmentService attachmentService;

    public AttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    @PostMapping("/api/tasks/{taskId}/attachments")
    @ResponseStatus(HttpStatus.CREATED)
    public AttachmentResponse upload(@PathVariable Long taskId, @RequestParam("file") MultipartFile file) throws IOException {
        return attachmentService.upload(taskId, file);
    }

    @GetMapping("/api/tasks/{taskId}/attachments")
    public List<AttachmentResponse> list(@PathVariable Long taskId) {
        return attachmentService.list(taskId);
    }

    @GetMapping("/api/attachments/{attachmentId}/download")
    public ResponseEntity<Resource> download(@PathVariable Long attachmentId) throws IOException {
        return attachmentService.download(attachmentId);
    }
}

