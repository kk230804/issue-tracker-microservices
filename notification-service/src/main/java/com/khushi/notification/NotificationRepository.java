package com.khushi.notification;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Plain JDBC: we write the SQL ourselves. The ? placeholders prevent SQL injection. */
@Repository
public class NotificationRepository {

    public record Notification(long id, long issueId, String message, Instant createdAt) {}

    private final JdbcTemplate jdbc;

    public NotificationRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void save(long issueId, String message) {
        jdbc.update("INSERT INTO notifications (issue_id, message) VALUES (?, ?)", issueId, message);
    }

    public List<Notification> latest() {
        return jdbc.query("SELECT id, issue_id, message, created_at FROM notifications ORDER BY id DESC LIMIT 50",
                (rs, row) -> {
                    Timestamp created = rs.getTimestamp("created_at");
                    return new Notification(rs.getLong("id"), rs.getLong("issue_id"),
                            rs.getString("message"), created.toInstant());
                });
    }
}
