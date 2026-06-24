package org.example.backend.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.backend.entity.Priority;
import org.example.backend.entity.Status;

import java.time.LocalDateTime;

@Getter
@Setter
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime dueDate;
    private LocalDateTime reminderTime;
    private Priority priority;
    private Status status;
    private Long categoryId;
    private String categoryName;
    private LocalDateTime createAt;
    private LocalDateTime updateAt;


    public TaskResponse(){
    }
    public TaskResponse(Long id, String title, String description,
                        LocalDateTime dueDate, LocalDateTime reminderTime,
                        Priority priority, Status status,
                        Long categoryId, String categoryName,
                        LocalDateTime createAt, LocalDateTime updateAt){
        this.id = id;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.reminderTime = reminderTime;
        this.priority = priority;
        this.status = status;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.createAt = createAt;
        this.updateAt = updateAt;
    }
}
