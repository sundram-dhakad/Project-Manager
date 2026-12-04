package com.devtrack.task.repository;

import com.devtrack.task.model.TaskHistory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TaskHistoryRepository {

    private final JdbcTemplate jdbcTemplate;

    public TaskHistoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<TaskHistory> rowMapper = (rs, rowNum) -> {
        TaskHistory th = new TaskHistory();
        th.setId(rs.getInt("id"));
        th.setTaskId(rs.getInt("task_id"));
        th.setOldStatus(rs.getString("old_status"));
        th.setNewStatus(rs.getString("new_status"));
        java.sql.Timestamp changed = rs.getTimestamp("changed_at");
        if (changed != null) th.setChangedAt(changed.toLocalDateTime());
        return th;
    };

    public void save(Integer taskId, String oldStatus, String newStatus) {
        String sql = "INSERT INTO task_history (task_id, old_status, new_status) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, taskId, oldStatus, newStatus);
    }

    public List<TaskHistory> findByTaskId(Integer taskId) {
        return jdbcTemplate.query("SELECT * FROM task_history WHERE task_id = ? ORDER BY changed_at DESC", rowMapper, taskId);
    }
}
