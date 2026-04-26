package com.collaborative_task_tracking_system.repository;

import com.collaborative_task_tracking_system.entity.Task;
import com.collaborative_task_tracking_system.entity.TaskStatus;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

public final class TaskSpecifications {

    private TaskSpecifications() {
    }

    public static Specification<Task> byProjectIds(List<Long> projectIds) {
        return (root, query, cb) -> root.get("project").get("id").in(projectIds);
    }

    public static Specification<Task> byProject(Long projectId) {
        return (root, query, cb) -> projectId == null ? cb.conjunction() : cb.equal(root.get("project").get("id"), projectId);
    }

    public static Specification<Task> byAssignee(Long assigneeId) {
        return (root, query, cb) -> assigneeId == null ? cb.conjunction() : cb.equal(root.get("assignee").get("id"), assigneeId);
    }

    public static Specification<Task> byStatus(TaskStatus status) {
        return (root, query, cb) -> status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    public static Specification<Task> bySearch(String queryText) {
        return (root, query, cb) -> {
            if (queryText == null || queryText.isBlank()) {
                return cb.conjunction();
            }
            String q = "%" + queryText.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), q),
                    cb.like(cb.lower(root.get("description")), q)
            );
        };
    }
}


