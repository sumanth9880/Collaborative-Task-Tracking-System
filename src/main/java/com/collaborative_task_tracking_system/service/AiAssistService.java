package com.collaborative_task_tracking_system.service;

import com.collaborative_task_tracking_system.dto.ai.TaskSummaryRequest;
import com.collaborative_task_tracking_system.dto.ai.TaskSummaryResponse;
import org.springframework.stereotype.Service;

@Service
public class AiAssistService {

    public TaskSummaryResponse generateDescription(TaskSummaryRequest request) {
        String compactNotes = request.notes().trim().replaceAll("\\s+", " ");
        String clippedNotes = compactNotes.length() > 240 ? compactNotes.substring(0, 240) + "..." : compactNotes;

        String generated = "Objective: " + request.title().trim() + "\n"
                + "Context: " + clippedNotes + "\n"
                + "Acceptance criteria:\n"
                + "- Work is implemented and peer reviewed\n"
                + "- Relevant tests pass\n"
                + "- Documentation is updated if behavior changes";

        return new TaskSummaryResponse(generated);
    }
}

