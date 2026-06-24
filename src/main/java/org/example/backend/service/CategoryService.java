package org.example.backend.service;

import org.example.backend.dto.request.CategoryRequest;
import org.example.backend.dto.response.CategoryResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CategoryService {
    List<CategoryResponse> getAllCategories(String email);
    CategoryResponse createCategory(CategoryRequest request, String email);
    CategoryResponse updateCategory(Long id, CategoryRequest request, String email);
    void deleteCategory(Long id, String email );
}
