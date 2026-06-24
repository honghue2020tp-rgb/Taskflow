package org.example.backend.controller;

import jakarta.validation.Valid;
import org.example.backend.dto.request.TaskRequest;
import org.example.backend.dto.response.TaskResponse;
import org.example.backend.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService taskService;
    public TaskController( TaskService taskService){
        this.taskService = taskService;
    }

    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks(@AuthenticationPrincipal UserDetails userDetails){
        return ResponseEntity.ok(taskService.getAllTasks(userDetails.getUsername()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ){
        return ResponseEntity.ok(taskService.getTaskById(id, userDetails.getUsername()));
    }
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody TaskRequest request,
            @AuthenticationPrincipal UserDetails userDetails
            ){
        return ResponseEntity.ok(taskService.createTask(request, userDetails.getUsername()));
    }
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ){
        return ResponseEntity.ok(taskService.updateTask(id, request, userDetails.getUsername()));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> updateTask(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userdetails
    ){
        taskService.deleteTask(id, userdetails.getUsername());
        Map<String, String> response = new HashMap<>();
        response.put("message", "Task deleted successfully");
        return ResponseEntity.ok(response);
    }
    @PatchMapping("/{id}/complete")
    public ResponseEntity<TaskResponse> markComplete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ){
        return ResponseEntity.ok(taskService.markComplete(id, userDetails.getUsername()));
    }
}
