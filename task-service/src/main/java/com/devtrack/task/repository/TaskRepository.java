package com.devtrack.task.repository;

import com.devtrack.task.model.Task;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class TaskRepository {

    private final JdbcTemplate jdbcTemplate;

    public TaskRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Task> rowMapper = (rs, rowNum) -> {
        Task task = new Task.Builder()
                .sprintId(rs.getInt("sprint_id"))
                .title(rs.getString("title"))
                .description(rs.getString("description"))
                .priority(rs.getString("priority"))
                .build();
        
        task.setId(rs.getInt("id"));
        task.setStatus(rs.getString("status"));
        java.sql.Timestamp created = rs.getTimestamp("created_at");
        if (created != null) task.setCreatedAt(created.toLocalDateTime());
        java.sql.Timestamp completed = rs.getTimestamp("completed_at");
        if (completed != null) task.setCompletedAt(completed.toLocalDateTime());
        
        return task;
    };

    public List<Task> findBySprintId(Integer sprintId) {
        String sql = "SELECT t.* FROM task t JOIN sprint s ON t.sprint_id = s.id WHERE s.id = ? ORDER BY t.created_at ASC";
        return jdbcTemplate.query(sql, rowMapper, sprintId);
    }

    public Task findById(Integer id) {
        List<Task> tasks = jdbcTemplate.query("SELECT * FROM task WHERE id = ?", rowMapper, id);
        return tasks.isEmpty() ? null : tasks.get(0);
    }

    public Task save(Task task) {
        String sql = "INSERT INTO task (sprint_id, title, description, priority, status) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setObject(1, task.getSprintId());
            ps.setString(2, task.getTitle());
            ps.setString(3, task.getDescription());
            ps.setString(4, task.getPriority());
            ps.setString(5, task.getStatus());
            return ps;
        }, keyHolder);

        if (keyHolder.getKeys() != null && keyHolder.getKeys().containsKey("id")) {
            task.setId(((Number) keyHolder.getKeys().get("id")).intValue());
        }
        return task;
    }

    public void updateStatus(Integer id, String status) {
        String sql;
        if ("DONE".equalsIgnoreCase(status)) {
            sql = "UPDATE task SET status = ?, completed_at = CURRENT_TIMESTAMP WHERE id = ?";
        } else {
            sql = "UPDATE task SET status = ?, completed_at = NULL WHERE id = ?";
        }
        jdbcTemplate.update(sql, status, id);
    }

    public void deleteById(Integer id) {
        jdbcTemplate.update("DELETE FROM task WHERE id = ?", id);
    }
}
