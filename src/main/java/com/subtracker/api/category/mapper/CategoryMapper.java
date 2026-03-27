package com.subtracker.api.category.mapper;

import com.subtracker.api.category.dto.CategoryResponse;
import com.subtracker.api.category.dto.CreateCategoryRequest;
import com.subtracker.api.category.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper for Category entity.
 */
@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "tenantId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Category toEntity(CreateCategoryRequest request);

    @Mapping(target = "subscriptionCount", ignore = true)
    CategoryResponse toResponse(Category category);

    default CategoryResponse toResponseWithCount(Category category, long subscriptionCount) {
        CategoryResponse response = toResponse(category);
        response.setSubscriptionCount(subscriptionCount);
        return response;
    }
}
