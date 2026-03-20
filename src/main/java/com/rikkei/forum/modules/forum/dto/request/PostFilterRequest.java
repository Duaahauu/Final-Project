package com.rikkei.forum.modules.forum.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PostFilterRequest {
    private String keyword;
    private String status;
    private Long authorId;
    private Long subForumId;
}