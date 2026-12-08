package com.campus.grievance.controller;

import com.campus.grievance.dto.ApiResponse;
import com.campus.grievance.entity.ComplaintCategory;
import com.campus.grievance.repository.ComplaintCategoryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final ComplaintCategoryRepository categoryRepository;

    public CategoryController(ComplaintCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ComplaintCategory>>> getAllCategories() {
        return ResponseEntity.ok(ApiResponse.success("Complaint categories retrieved successfully", categoryRepository.findAll()));
    }
}
