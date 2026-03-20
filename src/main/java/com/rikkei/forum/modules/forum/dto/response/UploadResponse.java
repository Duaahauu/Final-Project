package com.rikkei.forum.modules.forum.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UploadResponse {
    private Long id;
    private String url;
}
