package org.example.backend.controller;

import jakarta.validation.Valid;
import org.example.backend.dto.request.CategoryRequest;
import org.example.backend.dto.response.CategoryResponse;
import org.example.backend.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    public final CategoryService categoryService;

    public CategoryController(CategoryService categoryService){
        this.categoryService = categoryService;
    }
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategory(@AuthenticationPrincipal UserDetails userDetails){
        return ResponseEntity.ok(categoryService.getAllCategories(userDetails.getUsername()));
    }
    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(
            @RequestBody @Valid CategoryRequest request,
            @AuthenticationPrincipal UserDetails userDetails
            ){
        return ResponseEntity.ok(categoryService.createCategory(request, userDetails.getUsername()));
    }
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @RequestBody @Valid CategoryRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ){
        return ResponseEntity.ok(categoryService.updateCategory(id,request, userDetails.getUsername()));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteCategory(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ){
        categoryService.deleteCategory(id, userDetails.getUsername());
        Map<String ,String> response = new HashMap<>();
        response.put("message", "Category deleted successfully");
        return ResponseEntity.ok(response);
    }

}
