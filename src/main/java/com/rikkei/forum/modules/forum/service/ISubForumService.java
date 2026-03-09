package com.rikkei.forum.modules.forum.service;

import com.rikkei.forum.modules.forum.dto.request.SubForumRequest;
import com.rikkei.forum.modules.forum.dto.response.SubForumResponse;

import java.util.List;

public interface ISubForumService {
    List<SubForumResponse> getAllSubForums();
    List<SubForumResponse> getSubForumsByCategoryId(Integer categoryId);
    SubForumResponse getSubForumById(Integer id);
    SubForumResponse createSubForum(SubForumRequest request);
    void deleteSubForum(Integer id);
}
