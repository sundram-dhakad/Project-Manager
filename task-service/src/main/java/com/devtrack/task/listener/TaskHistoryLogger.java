package com.devtrack.task.listener;

import com.devtrack.task.repository.TaskHistoryRepository;
import org.springframework.stereotype.Component;

@Component
public class TaskHistoryLogger implements StatusChangeListener {

    private final TaskHistoryRepository historyRepository;

    public TaskHistoryLogger(TaskHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    @Override
    public void onStatusChanged(Integer taskId, String oldStatus, String newStatus) {
        historyRepository.save(taskId, oldStatus, newStatus);
    }
}
