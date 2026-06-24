package org.example.backend.dto.request;

import lombok.Setter;
import lombok.Getter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Getter
@Setter
public class CategoryRequest {

    @Size( max=50, message ="Category name must not exceed 50 characters")
    @NotBlank(message = "Category name is required")
    private String name;
}
