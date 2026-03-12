package com.rikkei.forum.modules.forum.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryResponse {
    private Long id;
    private String name;
    private String slug;
    private String description;
    private String iconUrl;
    private Boolean sortOrder;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
