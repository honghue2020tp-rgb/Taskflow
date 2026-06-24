package org.example.backend.dto.response;

import lombok.Setter;
import lombok.Getter;

import java.time.LocalDateTime;

@Setter
@Getter
public class CategoryResponse {
    private String name;
    private Long id;
    private LocalDateTime createAt;

    public CategoryResponse(){

    }
    public CategoryResponse( Long id, String name, LocalDateTime createAt){
        this.id = id;
        this.name = name;
        this.createAt = createAt;
    }
}

