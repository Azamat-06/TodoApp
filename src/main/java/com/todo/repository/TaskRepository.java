package com.todo.repository;

import com.todo.model.Task;
import com.todo.model.Task.Priority;
import com.todo.model.Task.Status;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TaskRepository {

    // ── DDL ──────────────────────────────────────────────────────────────────

    public void createTableIfNotExists() {
        String sql = """
                CREATE TABLE IF NOT EXISTS tasks (
                    id          SERIAL PRIMARY KEY,
                    title       VARCHAR(255) NOT NULL,
                    description TEXT,
                    priority    VARCHAR(10)  NOT NULL DEFAULT 'MEDIUM',
                    status      VARCHAR(15)  NOT NULL DEFAULT 'PENDING',
                    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
                    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
                );
                """;
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create tasks table: " + e.getMessage(), e);
        }
    }

    // ── CREATE ───────────────────────────────────────────────────────────────

    public Task create(Task task) {
        String sql = """
                INSERT INTO tasks (title, description, priority, status)
                VALUES (?, ?, ?, ?)
                RETURNING id, created_at, updated_at
                """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, task.getTitle());
            ps.setString(2, task.getDescription());
            ps.setString(3, task.getPriority().name());
            ps.setString(4, task.getStatus().name());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    task.setId(rs.getInt("id"));
                    task.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    task.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
                }
            }
            return task;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create task: " + e.getMessage(), e);
        }
    }

    // ── READ ALL ─────────────────────────────────────────────────────────────

    public List<Task> findAll() {
        String sql = "SELECT * FROM tasks ORDER BY created_at DESC";
        List<Task> tasks = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                tasks.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch tasks: " + e.getMessage(), e);
        }
        return tasks;
    }

    // ── READ BY ID ───────────────────────────────────────────────────────────

    public Optional<Task> findById(int id) {
        String sql = "SELECT * FROM tasks WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find task: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    // ── FILTER BY STATUS ─────────────────────────────────────────────────────

    public List<Task> findByStatus(Status status) {
        String sql = "SELECT * FROM tasks WHERE status = ? ORDER BY created_at DESC";
        List<Task> tasks = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) tasks.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to filter tasks: " + e.getMessage(), e);
        }
        return tasks;
    }

    // ── FILTER BY PRIORITY ───────────────────────────────────────────────────

    public List<Task> findByPriority(Priority priority) {
        String sql = "SELECT * FROM tasks WHERE priority = ? ORDER BY created_at DESC";
        List<Task> tasks = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, priority.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) tasks.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to filter tasks: " + e.getMessage(), e);
        }
        return tasks;
    }

    // ── UPDATE ───────────────────────────────────────────────────────────────

    public boolean update(Task task) {
        String sql = """
                UPDATE tasks
                SET title = ?, description = ?, priority = ?, status = ?, updated_at = NOW()
                WHERE id = ?
                """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, task.getTitle());
            ps.setString(2, task.getDescription());
            ps.setString(3, task.getPriority().name());
            ps.setString(4, task.getStatus().name());
            ps.setInt(5, task.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update task: " + e.getMessage(), e);
        }
    }

    // ── UPDATE STATUS ONLY ───────────────────────────────────────────────────

    public boolean updateStatus(int id, Status status) {
        String sql = "UPDATE tasks SET status = ?, updated_at = NOW() WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update status: " + e.getMessage(), e);
        }
    }

    // ── DELETE ───────────────────────────────────────────────────────────────

    public boolean delete(int id) {
        String sql = "DELETE FROM tasks WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete task: " + e.getMessage(), e);
        }
    }

    // ── STATS ────────────────────────────────────────────────────────────────

    public int countByStatus(Status status) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE status = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to count tasks: " + e.getMessage(), e);
        }
        return 0;
    }

    // ── MAPPER ───────────────────────────────────────────────────────────────

    private Task mapRow(ResultSet rs) throws SQLException {
        Task t = new Task();
        t.setId(rs.getInt("id"));
        t.setTitle(rs.getString("title"));
        t.setDescription(rs.getString("description"));
        t.setPriority(Priority.valueOf(rs.getString("priority")));
        t.setStatus(Status.valueOf(rs.getString("status")));
        t.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        t.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return t;
    }
}
