package com.rikkei.forum.modules.forum.controller;

import com.rikkei.forum.modules.forum.dto.request.SubForumRequest;
import com.rikkei.forum.modules.forum.dto.response.SubForumResponse;
import com.rikkei.forum.modules.forum.service.ISubForumService;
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

    private final ISubForumService subForumService;

    @GetMapping
    public ResponseEntity<List<SubForumResponse>> getAllSubForums() {
        return ResponseEntity.ok(subForumService.getAllSubForums());
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<SubForumResponse>> getSubForumsByCategoryId(@PathVariable Integer categoryId) {
        return ResponseEntity.ok(subForumService.getSubForumsByCategoryId(categoryId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubForumResponse> getSubForumById(@PathVariable Integer id) {
        return ResponseEntity.ok(subForumService.getSubForumById(id));
    }

    @PostMapping
    public ResponseEntity<SubForumResponse> createSubForum(@Valid @RequestBody SubForumRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(subForumService.createSubForum(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubForum(@PathVariable Integer id) {
        subForumService.deleteSubForum(id);
        return ResponseEntity.noContent().build();
    }
}
