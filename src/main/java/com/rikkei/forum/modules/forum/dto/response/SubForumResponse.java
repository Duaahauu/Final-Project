package com.rikkei.forum.modules.forum.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubForumResponse {
    private Long id;
    private Long categoryId;
    private String categoryName;
    private String name;
    private String slug;
    private String description;
    private Boolean sortOrder;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
