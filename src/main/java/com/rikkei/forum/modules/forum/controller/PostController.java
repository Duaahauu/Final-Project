package com.rikkei.forum.modules.forum.controller;

import com.rikkei.forum.modules.forum.dto.request.PostRequest;
import com.rikkei.forum.modules.forum.dto.response.PostAttachmentUploadResponse;
import com.rikkei.forum.modules.forum.dto.response.PostResponse;
import com.rikkei.forum.modules.forum.service.service.IPostAttachmentService;
import com.rikkei.forum.modules.forum.service.service.IPostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {

    private final IPostService postService;
    private final IPostAttachmentService postAttachmentService;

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

    @PreAuthorize("hasAnyRole('USER','MODERATOR','ADMIN')")
    @PostMapping
    public ResponseEntity<PostResponse> createPost(@Valid @RequestBody PostRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.createPost(request));
    }

    @PreAuthorize("hasAnyRole('MODERATOR','ADMIN')")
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

    @PreAuthorize("hasAnyRole('USER','MODERATOR','ADMIN')")
    @PostMapping(
            value = "/attachments/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<PostAttachmentUploadResponse> uploadPostAttachments(
            @RequestPart("files") List<MultipartFile> files
    ) {
        List<String> paths = postAttachmentService.upload(files);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(PostAttachmentUploadResponse.builder().paths(paths).build());
    }
}
