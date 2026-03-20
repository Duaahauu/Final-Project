package com.rikkei.forum.modules.forum.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PostFilterRequest {
    private String content;
    private String status;
    private Long authorId;
    private Long subForumId;
}