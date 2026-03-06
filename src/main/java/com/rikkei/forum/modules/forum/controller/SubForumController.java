package com.rikkei.forum.modules.forum.controller;

import com.rikkei.forum.modules.forum.dto.request.SubForumRequest;
import com.rikkei.forum.modules.forum.dto.response.ApiResponse;
import com.rikkei.forum.modules.forum.dto.response.SubForumResponse;
import com.rikkei.forum.modules.forum.service.SubForumService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sub-forums")
@RequiredArgsConstructor
public class SubForumController {

    private final SubForumService subForumService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<SubForumResponse>>> getAllSubForums() {
        List<SubForumResponse> subForums = subForumService.getAllSubForums();
        return ResponseEntity.ok(ApiResponse.success(subForums));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<List<SubForumResponse>>> getSubForumsByCategoryId(@PathVariable Integer categoryId) {
        List<SubForumResponse> subForums = subForumService.getSubForumsByCategoryId(categoryId);
        return ResponseEntity.ok(ApiResponse.success(subForums));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SubForumResponse>> getSubForumById(@PathVariable Integer id) {
        SubForumResponse subForum = subForumService.getSubForumById(id);
        return ResponseEntity.ok(ApiResponse.success(subForum));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SubForumResponse>> createSubForum(@Valid @RequestBody SubForumRequest request) {
        SubForumResponse subForum = subForumService.createSubForum(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(subForum));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSubForum(@PathVariable Integer id) {
        subForumService.deleteSubForum(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa sub-forum thành công", null));
    }
}
