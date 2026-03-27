package com.subtracker.api.category.controller;

import com.subtracker.api.category.dto.CategoryResponse;
import com.subtracker.api.category.dto.CreateCategoryRequest;
import com.subtracker.api.category.dto.UpdateCategoryRequest;
import com.subtracker.api.category.service.CategoryService;
import com.subtracker.api.shared.dto.ApiResponse;
import com.subtracker.api.user.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for category management.
 */
@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Categories", description = "Category management APIs")
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * Create a new category.
     */
    @PostMapping
    @Operation(summary = "Create category", description = "Create a new category for organizing subscriptions")
    public ResponseEntity<ApiResponse<CategoryResponse>> create(
            @Valid @RequestBody CreateCategoryRequest request,
            @AuthenticationPrincipal User user) {
        CategoryResponse response = categoryService.create(request, user);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Category created successfully"));
    }

    /**
     * Get a category by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get category", description = "Get a category by its ID")
    public ResponseEntity<ApiResponse<CategoryResponse>> getById(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        CategoryResponse response = categoryService.getById(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get all categories for the authenticated user.
     */
    @GetMapping
    @Operation(summary = "List categories", description = "Get all categories for the user")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAll(@AuthenticationPrincipal User user) {
        List<CategoryResponse> response = categoryService.getAllForUser(user.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Update a category.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update category", description = "Update an existing category")
    public ResponseEntity<ApiResponse<CategoryResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCategoryRequest request,
            @AuthenticationPrincipal User user) {
        CategoryResponse response = categoryService.update(id, request, user.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Category updated successfully"));
    }

    /**
     * Delete a category.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete category", description = "Delete a category")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        categoryService.delete(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Category deleted successfully"));
    }
}
