package com.rikkei.forum.modules.forum.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostResponse {
    private Long id;
    private Integer subForumId;
    private String subForumName;
    private Integer authorId;
    private String title;
    private String content;
    private String status;
    private Integer viewCount;
    private Integer commentCount;
    private Integer shareCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
