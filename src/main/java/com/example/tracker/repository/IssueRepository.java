package com.example.tracker.repository;

import com.example.tracker.entity.Issue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface IssueRepository extends JpaRepository<Issue, Long>, JpaSpecificationExecutor<Issue> {
    // Scoping the lookup by owner is what enforces "users only touch their own issues".
    Optional<Issue> findByIdAndUserId(Long id, Long userId);
}
