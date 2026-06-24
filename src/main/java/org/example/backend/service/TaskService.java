package org.example.backend.service;

import org.example.backend.dto.request.TaskRequest;
import org.example.backend.dto.response.TaskResponse;

import java.util.List;

public interface TaskService {
    List<TaskResponse> getAllTasks(String email);
    TaskResponse getTaskById(Long id, String email);
    TaskResponse createTask(TaskRequest request, String email);
    TaskResponse updateTask(Long id,TaskRequest request, String email);
    void deleteTask(Long id, String email);
    TaskResponse markComplete(Long id, String email);
}
