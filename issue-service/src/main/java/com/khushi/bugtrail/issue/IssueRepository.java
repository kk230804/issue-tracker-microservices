package com.khushi.bugtrail.issue;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface IssueRepository extends JpaRepository<Issue, Long>, JpaSpecificationExecutor<Issue> {

    /** EntityGraph loads reporter and assignee in the same query (avoids the N+1 problem). */
    @Override
    @EntityGraph(attributePaths = {"reporter", "assignee"})
    Page<Issue> findAll(Specification<Issue> spec, Pageable pageable);
}
