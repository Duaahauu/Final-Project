package com.rikkei.forum.modules.forum.service;

import com.rikkei.forum.modules.forum.dto.request.PostRequest;
import com.rikkei.forum.modules.forum.dto.response.PostResponse;

import java.util.List;

public interface IPostService {
    List<PostResponse> getAllPosts();
    List<PostResponse> getPostsBySubForumId(Integer subForumId);
    PostResponse getPostById(Long id);
    PostResponse createPost(PostRequest request);
    void deletePost(Long id);
}
