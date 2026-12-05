package com.khushi.bugtrail.issue;

import java.time.Duration;
import java.time.Instant;

/** Higher priority means an earlier deadline. */
public enum Priority {
    LOW(14), MEDIUM(7), HIGH(3), CRITICAL(1);

    private final int daysToResolve;

    Priority(int daysToResolve) {
        this.daysToResolve = daysToResolve;
    }

    public Instant dueFrom(Instant start) {
        return start.plus(Duration.ofDays(daysToResolve));
    }
}
