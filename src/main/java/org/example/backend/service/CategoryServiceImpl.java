package org.example.backend.service;
import org.springframework.transaction.annotation.Transactional;

import org.example.backend.dto.request.CategoryRequest;
import org.example.backend.dto.response.CategoryResponse;
import org.example.backend.entity.Category;
import org.example.backend.entity.User;
import org.example.backend.repository.CategoryRepository;
import org.example.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import org.springframework.security.access.AccessDeniedException;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class CategoryServiceImpl implements CategoryService{

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository, UserRepository userRepository){
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories(String email){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return categoryRepository.findByUserId(user.getId()).stream()
                .map(category -> new CategoryResponse(category.getId(), category.getName(),
                        category.getCreatedAt()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request, String email){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Category category = new Category();
        category.setName(request.getName());
        category.setUser(user);

        Category savedCategory = categoryRepository.save(category);
        return new CategoryResponse(savedCategory.getId(), savedCategory.getName(), savedCategory.getCreatedAt());
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request, String email){
        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new IllegalArgumentException("User not found"));

        Category category = categoryRepository.findById(id)
                .orElseThrow(()-> new IllegalArgumentException("Category not found"));

        if (!category.getUser().getId().equals(user.getId())){
            throw new AccessDeniedException("You do not have permission to update this category") ;
        }
        category.setName(request.getName());
        Category updateCategory = categoryRepository.save(category);
        return new CategoryResponse(updateCategory.getId(), updateCategory.getName(), updateCategory.getCreatedAt());
    }

    @Override
    @Transactional
    public void deleteCategory(Long id, String email){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        if(!category.getUser().getId().equals(user.getId())){
            throw new AccessDeniedException("You do not have permission to delete this category");
        }
        categoryRepository.delete(category);
    }
}
