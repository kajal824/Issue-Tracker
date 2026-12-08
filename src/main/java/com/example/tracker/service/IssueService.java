package com.example.tracker.service;

import com.example.tracker.dto.IssueDtos.IssueRequest;
import com.example.tracker.dto.IssueDtos.IssueResponse;
import com.example.tracker.entity.Issue;
import com.example.tracker.entity.Priority;
import com.example.tracker.entity.Status;
import com.example.tracker.exception.ApiException;
import com.example.tracker.repository.IssueRepository;
import com.example.tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IssueService {

    private final IssueRepository issues;
    private final UserRepository users;

    @Transactional(readOnly = true)
    public List<IssueResponse> list(Long userId, String search, Status status, Priority priority) {
        // Owner filter is always applied; the other filters are added only when provided.
        Specification<Issue> spec = (root, q, cb) -> cb.equal(root.get("user").get("id"), userId);
        if (StringUtils.hasText(search)) {
            spec = spec.and(titleContains(search.trim()));
        }
        if (status != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("status"), status));
        }
        if (priority != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("priority"), priority));
        }
        return issues.findAll(spec, Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream().map(IssueResponse::from).toList();
    }

    @Transactional
    public IssueResponse create(Long userId, IssueRequest req) {
        Issue issue = new Issue();
        issue.setUser(users.getReferenceById(userId));
        apply(issue, req);
        return IssueResponse.from(issues.saveAndFlush(issue));
    }

    @Transactional
    public IssueResponse update(Long userId, Long id, IssueRequest req) {
        Issue issue = findOwned(userId, id);
        apply(issue, req);
        return IssueResponse.from(issues.saveAndFlush(issue));
    }

    @Transactional
    public void delete(Long userId, Long id) {
        issues.delete(findOwned(userId, id));
    }

    // Someone else's issue and a missing issue both give 404, so ids can't be probed.
    private Issue findOwned(Long userId, Long id) {
        return issues.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Issue not found"));
    }

    private void apply(Issue issue, IssueRequest req) {
        issue.setTitle(req.title().trim());
        issue.setDescription(req.description() == null ? "" : req.description().trim());
        issue.setPriority(req.priority());
        issue.setStatus(req.status());
    }

    // Case-insensitive "contains"; %, _ and \ typed by the user are escaped so they match literally.
    private Specification<Issue> titleContains(String text) {
        String escaped = text.toLowerCase().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return (root, q, cb) -> cb.like(cb.lower(root.get("title")), "%" + escaped + "%", '\\');
    }
}
