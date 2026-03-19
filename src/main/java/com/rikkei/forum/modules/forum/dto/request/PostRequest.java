package com.rikkei.forum.modules.forum.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostRequest {

    @NotNull(message = "Sub-forum ID không được để trống")
    private Long subForumId;

    @NotNull(message = "Author ID không được để trống")
    private Long authorId;

    @NotBlank(message = "Tiêu đề không được để trống")
    @Size(max = 100, message = "Tiêu đề tối đa 100 ký tự")
    private String title;

    @NotBlank(message = "Nội dung không được để trống")
    private String content;

    @Size(max = 5, message = "Mỗi bài tối đa 5 tệp đính kèm")
    private List<String> attachments;

    private String status;
}
