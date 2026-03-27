package com.subtracker.api.category.service;

import com.subtracker.api.category.dto.CategoryResponse;
import com.subtracker.api.category.dto.CreateCategoryRequest;
import com.subtracker.api.category.dto.UpdateCategoryRequest;
import com.subtracker.api.category.entity.Category;
import com.subtracker.api.category.mapper.CategoryMapper;
import com.subtracker.api.category.repository.CategoryRepository;
import com.subtracker.api.shared.exception.BadRequestException;
import com.subtracker.api.shared.exception.ResourceNotFoundException;
import com.subtracker.api.subscription.repository.SubscriptionRepository;
import com.subtracker.api.tenant.context.TenantContext;
import com.subtracker.api.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for category management operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final CategoryMapper categoryMapper;

    /**
     * Create a new category.
     */
    @Transactional
    public CategoryResponse create(CreateCategoryRequest request, User user) {
        log.info("Creating category '{}' for user {}", request.getName(), user.getId());
        
        // Check for duplicate name
        if (categoryRepository.existsByUserIdAndNameIgnoreCase(user.getId(), request.getName())) {
            throw new BadRequestException("Category with name '" + request.getName() + "' already exists");
        }
        
        Category category = categoryMapper.toEntity(request);
        category.setUser(user);
        category.setTenantId(TenantContext.getTenantId());
        
        category = categoryRepository.save(category);
        log.info("Category created with ID: {}", category.getId());
        
        return categoryMapper.toResponseWithCount(category, 0);
    }

    /**
     * Get a category by ID.
     */
    @Transactional(readOnly = true)
    public CategoryResponse getById(UUID id, UUID userId) {
        Category category = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        
        long subscriptionCount = subscriptionRepository.countByUserId(userId);
        return categoryMapper.toResponseWithCount(category, subscriptionCount);
    }

    /**
     * Get all categories for a user.
     */
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllForUser(UUID userId) {
        List<Category> categories = categoryRepository.findByUserIdOrderByDisplayOrderAsc(userId);
        return categories.stream()
                .map(cat -> {
                    // TODO: Optimize this with a single query that gets counts for all categories
                    return categoryMapper.toResponseWithCount(cat, 0);
                })
                .toList();
    }

    /**
     * Update a category.
     */
    @Transactional
    public CategoryResponse update(UUID id, UpdateCategoryRequest request, UUID userId) {
        log.info("Updating category {} for user {}", id, userId);
        
        Category category = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        
        // Check for duplicate name if name is being changed
        if (request.getName() != null && !request.getName().equalsIgnoreCase(category.getName())) {
            if (categoryRepository.existsByUserIdAndNameIgnoreCase(userId, request.getName())) {
                throw new BadRequestException("Category with name '" + request.getName() + "' already exists");
            }
            category.setName(request.getName());
        }
        
        if (request.getColor() != null) {
            category.setColor(request.getColor());
        }
        if (request.getIcon() != null) {
            category.setIcon(request.getIcon());
        }
        if (request.getDescription() != null) {
            category.setDescription(request.getDescription());
        }
        if (request.getDisplayOrder() != null) {
            category.setDisplayOrder(request.getDisplayOrder());
        }
        
        category = categoryRepository.save(category);
        log.info("Category {} updated", id);
        
        return categoryMapper.toResponseWithCount(category, 0);
    }

    /**
     * Delete a category.
     */
    @Transactional
    public void delete(UUID id, UUID userId) {
        log.info("Deleting category {} for user {}", id, userId);
        
        Category category = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        
        // TODO: Check if category has subscriptions and handle accordingly
        // Could either prevent deletion or set subscriptions' category to null
        
        categoryRepository.delete(category);
        log.info("Category {} deleted", id);
    }
}
