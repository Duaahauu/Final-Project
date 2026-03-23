package com.rikkei.forum.modules.forum.service.service;

import com.rikkei.forum.modules.forum.dto.request.PostRequest;
import com.rikkei.forum.modules.forum.dto.request.PostUpdateRequest;
import com.rikkei.forum.modules.forum.dto.response.PostResponse;

import java.util.List;

public interface IPostService {
    List<PostResponse> getAllPosts();
    List<PostResponse> getPostsBySubForumId(Long subForumId);
    PostResponse getPostById(Long id);
    PostResponse createPost(PostRequest request);
    PostResponse updatePost(Long id, Long requesterId, boolean canEditAny, PostUpdateRequest request);
    void deletePost(Long id, Long requesterId, boolean canDeleteAny);
}
