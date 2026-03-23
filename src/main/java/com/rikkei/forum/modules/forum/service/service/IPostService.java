package com.rikkei.forum.modules.forum.service.service;

import com.rikkei.forum.modules.forum.dto.request.PostFilterRequest;
import com.rikkei.forum.modules.forum.dto.request.PostRequest;
import com.rikkei.forum.modules.forum.dto.request.PostUpdateRequest;
import com.rikkei.forum.modules.forum.dto.response.PostResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IPostService {
    Page<PostResponse> getAllPosts(Pageable pageable);
    Page<PostResponse> getPostsBySubForumId(Long subForumId, Pageable pageable);
    Page<PostResponse> filterPosts(PostFilterRequest filter, Pageable pageable);
    PostResponse getPostById(Long id);
    PostResponse createPost(PostRequest request);
    PostResponse updatePost(Long id, Long requesterId, boolean canEditAny, PostUpdateRequest request);
    void deletePost(Long id, Long requesterId, boolean canDeleteAny);
}
