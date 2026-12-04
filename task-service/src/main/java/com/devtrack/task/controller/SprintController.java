package com.devtrack.task.controller;

import com.devtrack.task.dto.CreateSprintRequest;
import com.devtrack.task.dto.SprintProgressResponse;
import com.devtrack.task.model.Sprint;
import com.devtrack.task.model.Task;
import com.devtrack.task.service.SprintService;
import com.devtrack.task.service.TaskService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sprints")
public class SprintController {

    private final SprintService sprintService;
    private final TaskService taskService;

    public SprintController(SprintService sprintService, TaskService taskService) {
        this.sprintService = sprintService;
        this.taskService = taskService;
    }

    @GetMapping
    public List<Sprint> listAll() {
        return sprintService.findAll();
    }

    @PostMapping
    public Sprint create(@RequestBody CreateSprintRequest request) {
        return sprintService.create(request);
    }

    @GetMapping("/{id}/progress")
    public SprintProgressResponse getProgress(@PathVariable Integer id, @RequestParam(required = false) String strategy) {
        return sprintService.getProgress(id, strategy);
    }

    @GetMapping("/{id}/tasks")
    public List<Task> getTasks(@PathVariable Integer id) {
        return taskService.findBySprintId(id);
    }
}
