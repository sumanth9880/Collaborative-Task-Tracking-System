package com.collaborative_task_tracking_system.controller;

import com.collaborative_task_tracking_system.dto.ai.TaskSummaryRequest;
import com.collaborative_task_tracking_system.dto.ai.TaskSummaryResponse;
import com.collaborative_task_tracking_system.service.AiAssistService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiAssistController {

    private final AiAssistService aiAssistService;

    public AiAssistController(AiAssistService aiAssistService) {
        this.aiAssistService = aiAssistService;
    }

    @PostMapping("/task-summary")
    public TaskSummaryResponse generateTaskSummary(@Valid @RequestBody TaskSummaryRequest request) {
        return aiAssistService.generateDescription(request);
    }
}

