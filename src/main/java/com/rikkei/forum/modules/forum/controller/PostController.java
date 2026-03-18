package com.rikkei.forum.modules.forum.controller;

import com.rikkei.forum.modules.forum.dto.request.PostRequest;
import com.rikkei.forum.modules.forum.dto.request.PostUpdateRequest;
import com.rikkei.forum.modules.forum.dto.response.PostResponse;
import com.rikkei.forum.modules.forum.service.service.IPostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {

    private final IPostService postService;

    @GetMapping
    public ResponseEntity<List<PostResponse>> getAllPosts() {
        return ResponseEntity.ok(postService.getAllPosts());
    }

    @GetMapping("/sub-forum/{subForumId}")
    public ResponseEntity<List<PostResponse>> getPostsBySubForumId(@PathVariable Long subForumId) {
        return ResponseEntity.ok(postService.getPostsBySubForumId(subForumId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPostById(@PathVariable Long id) {
        return ResponseEntity.ok(postService.getPostById(id));
    }

    @PostMapping
    public ResponseEntity<PostResponse> createPost(@Valid @RequestBody PostRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.createPost(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostResponse> updatePost(
            @PathVariable Long id,
            @Valid @RequestBody PostUpdateRequest request,
            @AuthenticationPrincipal Long userId,
            Authentication authentication) {
        boolean canEditAny = authentication != null
                && authentication.getAuthorities() != null
                && authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()) || "ROLE_MODERATOR".equals(a.getAuthority()));
        return ResponseEntity.ok(postService.updatePost(id, request, userId, canEditAny));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId,
            Authentication authentication) {
        boolean canDeleteAny = authentication != null
                && authentication.getAuthorities() != null
                && authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()) || "ROLE_MODERATOR".equals(a.getAuthority()));
        postService.deletePost(id, userId, canDeleteAny);
        return ResponseEntity.noContent().build();
    }
}
