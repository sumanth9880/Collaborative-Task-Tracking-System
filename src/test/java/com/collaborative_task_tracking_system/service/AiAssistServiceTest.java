package com.collaborative_task_tracking_system.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.collaborative_task_tracking_system.dto.ai.TaskSummaryRequest;
import org.junit.jupiter.api.Test;

class AiAssistServiceTest {

    private final AiAssistService service = new AiAssistService();

    @Test
    void generateDescriptionIncludesTitleAndAcceptanceCriteria() {
        TaskSummaryRequest request = new TaskSummaryRequest(
                "Implement auth",
                "Need JWT login and profile endpoint"
        );

        String result = service.generateDescription(request).generatedDescription();

        assertTrue(result.contains("Implement auth"));
        assertTrue(result.contains("Acceptance criteria"));
    }
}

