package com.khushi.bugtrail.issue;

/** An in-app event: something happened to an issue. */
public record IssueChanged(Long issueId, String message) {}
