package com.example.tracker.controller;

import com.example.tracker.dto.IssueDtos.IssueRequest;
import com.example.tracker.dto.IssueDtos.IssueResponse;
import com.example.tracker.entity.Priority;
import com.example.tracker.entity.Status;
import com.example.tracker.service.IssueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/issues")
@RequiredArgsConstructor
public class IssueController {

    private final IssueService service;

    // GET /api/issues?search=login&status=OPEN&priority=HIGH  (all params optional)
    @GetMapping
    public List<IssueResponse> list(@AuthenticationPrincipal Long userId,
                                    @RequestParam(required = false) String search,
                                    @RequestParam(required = false) Status status,
                                    @RequestParam(required = false) Priority priority) {
        return service.list(userId, search, status, priority);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IssueResponse create(@AuthenticationPrincipal Long userId, @Valid @RequestBody IssueRequest req) {
        return service.create(userId, req);
    }

    @PutMapping("/{id}")
    public IssueResponse update(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                                @Valid @RequestBody IssueRequest req) {
        return service.update(userId, id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        service.delete(userId, id);
    }
}
