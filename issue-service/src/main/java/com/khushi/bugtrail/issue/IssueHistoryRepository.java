package com.khushi.bugtrail.issue;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IssueHistoryRepository extends JpaRepository<IssueHistory, Long> {
    List<IssueHistory> findByIssueIdOrderByIdAsc(Long issueId);
}
