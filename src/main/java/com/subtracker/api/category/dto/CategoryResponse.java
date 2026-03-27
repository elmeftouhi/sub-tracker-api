package com.subtracker.api.category.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for category response data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse {

    private UUID id;
    private String name;
    private String color;
    private String icon;
    private String description;
    private Integer displayOrder;
    private long subscriptionCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
