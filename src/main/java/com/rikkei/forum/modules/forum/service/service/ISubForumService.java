package com.rikkei.forum.modules.forum.service.service;

import com.rikkei.forum.modules.forum.dto.request.SubForumRequest;
import com.rikkei.forum.modules.forum.dto.response.SubForumResponse;

import java.util.List;

public interface ISubForumService {
    List<SubForumResponse> getAllSubForums();
    List<SubForumResponse> getSubForumsByCategoryId(Long categoryId);
    SubForumResponse getSubForumById(Long id);
    SubForumResponse createSubForum(SubForumRequest request);
    void deleteSubForum(Long id);
}
