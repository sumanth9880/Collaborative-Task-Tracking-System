package com.collaborative_task_tracking_system.service;

import com.collaborative_task_tracking_system.dto.attachment.AttachmentResponse;
import com.collaborative_task_tracking_system.entity.AppUser;
import com.collaborative_task_tracking_system.entity.Task;
import com.collaborative_task_tracking_system.entity.TaskAttachment;
import com.collaborative_task_tracking_system.exception.ResourceNotFoundException;
import com.collaborative_task_tracking_system.mapper.ResponseMapper;
import com.collaborative_task_tracking_system.repository.TaskAttachmentRepository;
import com.collaborative_task_tracking_system.security.CurrentUserService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AttachmentService {

    private final TaskService taskService;
    private final TaskAttachmentRepository taskAttachmentRepository;
    private final CurrentUserService currentUserService;
    private final ProjectAccessService projectAccessService;
    private final ResponseMapper mapper;
    private final Path uploadDir;

    public AttachmentService(
            TaskService taskService,
            TaskAttachmentRepository taskAttachmentRepository,
            CurrentUserService currentUserService,
            ProjectAccessService projectAccessService,
            ResponseMapper mapper,
            @Value("${app.upload.dir:uploads}") String uploadDir
    ) throws IOException {
        this.taskService = taskService;
        this.taskAttachmentRepository = taskAttachmentRepository;
        this.currentUserService = currentUserService;
        this.projectAccessService = projectAccessService;
        this.mapper = mapper;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.uploadDir);
    }

    @Transactional
    public AttachmentResponse upload(Long taskId, MultipartFile file) throws IOException {
        AppUser actor = currentUserService.getCurrentUser();
        Task task = taskService.getTaskOrThrow(taskId);
        projectAccessService.requireProjectMember(task.getProject().getId(), actor.getId());

        String originalFileName = file.getOriginalFilename() == null ? "attachment" : file.getOriginalFilename();
        String storedName = UUID.randomUUID() + "_" + originalFileName.replaceAll("[^a-zA-Z0-9.\\-_]", "_");
        Path target = uploadDir.resolve(storedName);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        TaskAttachment attachment = new TaskAttachment();
        attachment.setTask(task);
        attachment.setUploader(actor);
        attachment.setOriginalFileName(originalFileName);
        attachment.setStoredFileName(storedName);
        attachment.setContentType(file.getContentType() == null ? MediaType.APPLICATION_OCTET_STREAM_VALUE : file.getContentType());
        attachment.setSize(file.getSize());

        return mapper.toAttachmentResponse(taskAttachmentRepository.save(attachment));
    }

    public List<AttachmentResponse> list(Long taskId) {
        AppUser actor = currentUserService.getCurrentUser();
        Task task = taskService.getTaskOrThrow(taskId);
        projectAccessService.requireProjectMember(task.getProject().getId(), actor.getId());
        return taskAttachmentRepository.findByTaskIdOrderByUploadedAtDesc(taskId).stream()
                .map(mapper::toAttachmentResponse)
                .toList();
    }

    public ResponseEntity<Resource> download(Long attachmentId) throws IOException {
        AppUser actor = currentUserService.getCurrentUser();
        TaskAttachment attachment = taskAttachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found"));

        projectAccessService.requireProjectMember(attachment.getTask().getProject().getId(), actor.getId());

        Path filePath = uploadDir.resolve(attachment.getStoredFileName()).normalize();
        Resource resource = new UrlResource(filePath.toUri());
        if (!resource.exists()) {
            throw new ResourceNotFoundException("Attachment file not found");
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + attachment.getOriginalFileName() + "\"")
                .contentType(MediaType.parseMediaType(attachment.getContentType()))
                .body(resource);
    }
}

