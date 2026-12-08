package com.example.tracker.dto;

import com.example.tracker.entity.Issue;
import com.example.tracker.entity.Priority;
import com.example.tracker.entity.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class IssueDtos {
    private IssueDtos() {}

    public record IssueRequest(
            @NotBlank @Size(max = 100) String title,
            @Size(max = 1000) String description,
            @NotNull Priority priority,
            @NotNull Status status) {}

    public record IssueResponse(Long id, String title, String description, Priority priority,
                                Status status, Instant createdAt, Instant updatedAt) {
        public static IssueResponse from(Issue i) {
            return new IssueResponse(i.getId(), i.getTitle(), i.getDescription(), i.getPriority(),
                    i.getStatus(), i.getCreatedAt(), i.getUpdatedAt());
        }
    }
}
