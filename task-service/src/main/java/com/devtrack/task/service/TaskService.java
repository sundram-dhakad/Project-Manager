package com.devtrack.task.service;

import com.devtrack.task.dto.CreateTaskRequest;
import com.devtrack.task.listener.StatusChangeListener;
import com.devtrack.task.model.Task;
import com.devtrack.task.model.TaskHistory;
import com.devtrack.task.repository.TaskHistoryRepository;
import com.devtrack.task.repository.SprintRepository;
import com.devtrack.task.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final SprintRepository sprintRepository;
    private final TaskHistoryRepository taskHistoryRepository;
    private final StatusChangeListener statusChangeListener;

    public TaskService(TaskRepository taskRepository, SprintRepository sprintRepository,
                       TaskHistoryRepository taskHistoryRepository, StatusChangeListener statusChangeListener) {
        this.taskRepository = taskRepository;
        this.sprintRepository = sprintRepository;
        this.taskHistoryRepository = taskHistoryRepository;
        this.statusChangeListener = statusChangeListener;
    }

    @Transactional
    public Task create(CreateTaskRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }
        if (request.getSprintId() == null || request.getSprintId() <= 0) {
            throw new IllegalArgumentException("A valid sprint is required");
        }
        if (sprintRepository.findById(request.getSprintId()) == null) {
            throw new NoSuchElementException("Sprint not found");
        }
        String title = request.getTitle() == null ? "" : request.getTitle().trim();
        if (title.isEmpty() || title.length() > 255) {
            throw new IllegalArgumentException("Task title must contain 1 to 255 characters");
        }
        String priority = request.getPriority() == null ? "MEDIUM" : request.getPriority().trim().toUpperCase(Locale.ROOT);
        if (!Set.of("LOW", "MEDIUM", "HIGH").contains(priority)) {
            throw new IllegalArgumentException("Priority must be LOW, MEDIUM, or HIGH");
        }

        Task task = new Task.Builder()
                .sprintId(request.getSprintId())
                .title(title)
                .description(request.getDescription())
                .priority(priority)
                .build();
        
        Task savedTask = taskRepository.save(task);
        statusChangeListener.onStatusChanged(savedTask.getId(), null, savedTask.getStatus());
        return savedTask;
    }

    @Transactional
    public void updateStatus(Integer taskId, String newStatus) {
        Task task = taskRepository.findById(taskId);
        if (task == null) {
            throw new NoSuchElementException("Task not found");
        }
        if (newStatus == null || !Set.of("TODO", "IN_PROGRESS", "DONE")
                .contains(newStatus.trim().toUpperCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Status must be TODO, IN_PROGRESS, or DONE");
        }
        newStatus = newStatus.trim().toUpperCase(Locale.ROOT);

        String oldStatus = task.getStatus();
        if (!oldStatus.equalsIgnoreCase(newStatus)) {
            taskRepository.updateStatus(taskId, newStatus);
            statusChangeListener.onStatusChanged(taskId, oldStatus, newStatus);
        }
    }

    public List<Task> findBySprintId(Integer sprintId) {
        if (sprintId == null || sprintId <= 0) {
            throw new IllegalArgumentException("A valid sprint is required");
        }
        if (sprintRepository.findById(sprintId) == null) {
            throw new NoSuchElementException("Sprint not found");
        }
        return taskRepository.findBySprintId(sprintId);
    }

    public List<TaskHistory> getHistory(Integer taskId) {
        if (taskRepository.findById(taskId) == null) {
            throw new NoSuchElementException("Task not found");
        }
        return taskHistoryRepository.findByTaskId(taskId);
    }

    public void delete(Integer taskId) {
        if (taskRepository.findById(taskId) == null) {
            throw new NoSuchElementException("Task not found");
        }
        taskRepository.deleteById(taskId);
    }
}
