package com.devtrack.task.listener;

public interface StatusChangeListener {
    void onStatusChanged(Integer taskId, String oldStatus, String newStatus);
}
