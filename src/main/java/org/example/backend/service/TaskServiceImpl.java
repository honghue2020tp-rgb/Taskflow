package org.example.backend.service;

import org.example.backend.dto.request.TaskRequest;
import org.example.backend.dto.response.TaskResponse;
import org.example.backend.entity.Category; // ĐÃ SỬA: Import đúng thực thể Category
import org.example.backend.entity.Priority;
import org.example.backend.entity.Status;
import org.example.backend.entity.Task;
import org.example.backend.entity.User;
import org.example.backend.repository.CategoryRepository; // ĐÃ THÊM
import org.example.backend.repository.TaskRepository;
import org.example.backend.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository; // ĐÃ THÊM

    // Constructor injection đầy đủ 3 repository
    public TaskServiceImpl(TaskRepository taskRepository,
                           UserRepository userRepository,
                           CategoryRepository categoryRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks(String email) { // ĐÃ SỬA: Thêm chữ 's' thành getAllTasks
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return taskRepository.findByUserId(user.getId()).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));

        if (!task.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to view this task");
        }

        return convertToResponse(task);
    }

    @Override
    @Transactional
    public TaskResponse createTask(TaskRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found"));
            // Kiểm tra danh mục đó có thuộc sở hữu của user hiện tại không
            if (!category.getUser().getId().equals(user.getId())) {
                throw new AccessDeniedException("You do not have permission to use this category");
            }
        }

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());
        task.setReminderTime(request.getReminderTime());
        // Chuyển String gửi lên thành Enum
        task.setPriority(Priority.valueOf(request.getPriority().toUpperCase()));
        task.setStatus(request.getStatus() != null ? Status.valueOf(request.getStatus().toUpperCase()) : Status.TODO);
        task.setUser(user);
        task.setCategory(category);

        Task savedTask = taskRepository.save(task);
        return convertToResponse(savedTask);
    }

    @Override
    @Transactional
    public TaskResponse updateTask(Long id, TaskRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));

        if (!task.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to update this task");
        }

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found"));
            if (!category.getUser().getId().equals(user.getId())) {
                throw new AccessDeniedException("You do not have permission to use this category");
            }
        }

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());
        task.setReminderTime(request.getReminderTime());
        task.setPriority(Priority.valueOf(request.getPriority().toUpperCase()));
        task.setStatus(Status.valueOf(request.getStatus().toUpperCase()));
        task.setCategory(category);

        Task updatedTask = taskRepository.save(task);
        return convertToResponse(updatedTask);
    }

    @Override
    @Transactional
    public void deleteTask(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));

        if (!task.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to delete this task");
        }

        taskRepository.delete(task);
    }

    @Override
    @Transactional
    public TaskResponse markComplete(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));

        if (!task.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to complete this task");
        }

        task.setStatus(Status.COMPLETED);
        Task updatedTask = taskRepository.save(task);
        return convertToResponse(updatedTask);
    }

    // Hàm phụ trợ để chuyển đổi Entity Task sang DTO TaskResponse
    private TaskResponse convertToResponse(Task task) {
        Long categoryId = task.getCategory() != null ? task.getCategory().getId() : null;
        String categoryName = task.getCategory() != null ? task.getCategory().getName() : null;

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getDueDate(),
                task.getReminderTime(),
                task.getPriority(),
                task.getStatus(),
                categoryId,
                categoryName,
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
