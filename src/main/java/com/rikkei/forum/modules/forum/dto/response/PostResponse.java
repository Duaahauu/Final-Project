package com.rikkei.forum.modules.forum.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostResponse {
    private Long id;
    private Long subForumId;
    private String subForumName;
    private Long authorId;
    private String authorName;
    private String title;
    private String content;
    private List<String> attachments;
    private String status;
    private Integer viewCount;
    private Integer commentCount;
    private Integer shareCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
