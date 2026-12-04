package com.devtrack.task.repository;

import com.devtrack.task.model.Sprint;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class SprintRepository {

    private final JdbcTemplate jdbcTemplate;

    public SprintRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Sprint> rowMapper = (rs, rowNum) -> {
        Sprint sprint = new Sprint();
        sprint.setId(rs.getInt("id"));
        sprint.setName(rs.getString("name"));
        java.sql.Date start = rs.getDate("start_date");
        if (start != null) sprint.setStartDate(start.toLocalDate());
        java.sql.Date end = rs.getDate("end_date");
        if (end != null) sprint.setEndDate(end.toLocalDate());
        java.sql.Timestamp created = rs.getTimestamp("created_at");
        if (created != null) sprint.setCreatedAt(created.toLocalDateTime());
        return sprint;
    };

    public List<Sprint> findAll() {
        return jdbcTemplate.query("SELECT * FROM sprint ORDER BY start_date DESC", rowMapper);
    }

    public Sprint findById(Integer id) {
        List<Sprint> sprints = jdbcTemplate.query("SELECT * FROM sprint WHERE id = ?", rowMapper, id);
        return sprints.isEmpty() ? null : sprints.get(0);
    }

    public Sprint save(Sprint sprint) {
        String sql = "INSERT INTO sprint (name, start_date, end_date) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, sprint.getName());
            ps.setObject(2, sprint.getStartDate());
            ps.setObject(3, sprint.getEndDate());
            return ps;
        }, keyHolder);

        if (keyHolder.getKeys() != null && keyHolder.getKeys().containsKey("id")) {
            sprint.setId(((Number) keyHolder.getKeys().get("id")).intValue());
        }
        return sprint;
    }
}
