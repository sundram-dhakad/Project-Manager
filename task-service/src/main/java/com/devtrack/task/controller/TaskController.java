package com.devtrack.task.controller;

import com.devtrack.task.dto.CreateTaskRequest;
import com.devtrack.task.dto.UpdateTaskStatusRequest;
import com.devtrack.task.model.Task;
import com.devtrack.task.model.TaskHistory;
import com.devtrack.task.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public Task create(@RequestBody CreateTaskRequest request) {
        return taskService.create(request);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> updateStatus(@PathVariable Integer id, @RequestBody UpdateTaskStatusRequest request) {
        taskService.updateStatus(id, request.getNewStatus());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/history")
    public List<TaskHistory> getHistory(@PathVariable Integer id) {
        return taskService.getHistory(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        taskService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
