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
    private String title;
    private String content;
    private List<String> tags;
    private List<String> attachmentUrls;
    private String status;
    private Integer viewCount;
    private Integer commentCount;
    private Integer shareCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
