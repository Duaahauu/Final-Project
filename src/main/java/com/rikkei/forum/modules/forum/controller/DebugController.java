package com.rikkei.forum.modules.forum.controller;

import com.rikkei.forum.common.enums.PostStatus;
import com.rikkei.forum.modules.forum.model.entity.Category;
import com.rikkei.forum.modules.forum.model.entity.Post;
import com.rikkei.forum.modules.forum.model.entity.SubForum;
import com.rikkei.forum.modules.forum.repository.CategoryRepository;
import com.rikkei.forum.modules.forum.repository.PostRepository;
import com.rikkei.forum.modules.forum.repository.SubForumRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/debug")
@RequiredArgsConstructor
public class DebugController {

    private final CategoryRepository categoryRepository;
    private final SubForumRepository subForumRepository;
    private final PostRepository postRepository;

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {
        Map<String, Object> counts = new LinkedHashMap<>();
        counts.put("categories", categoryRepository.count());
        counts.put("subForums", subForumRepository.count());
        counts.put("posts", postRepository.count());
        counts.put("subForumList", subForumRepository.findAll().stream().map(sf -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", sf.getId());
            m.put("name", sf.getName());
            return m;
        }).toList());
        return ResponseEntity.ok(counts);
    }

    @GetMapping("/create-post")
    @Transactional
    public ResponseEntity<Map<String, Object>> createPostDirect(
            @RequestParam Integer subForumId,
            @RequestParam(defaultValue = "Test Post") String title) {

        Map<String, Object> result = new LinkedHashMap<>();

        try {
            SubForum subForum = subForumRepository.findById(subForumId).orElse(null);
            if (subForum == null) {
                result.put("error", "SubForum id=" + subForumId + " KHÔNG TỒN TẠI!");
                return ResponseEntity.status(404).body(result);
            }
            result.put("foundSubForum", subForum.getName());

            Post post = new Post();
            post.setSubForum(subForum);
            post.setAuthorId(1L);
            post.setTitle(title);
            post.setContent("Noi dung test");
            post.setStatus(PostStatus.APPROVED);
            post.setViewCount(0);
            post.setCommentCount(0);
            post.setShareCount(0);

            post = postRepository.save(post);
            postRepository.flush();

            result.put("postId", post.getId());
            result.put("title", post.getTitle());
            result.put("success", true);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Throwable root = e;
            while (root.getCause() != null) root = root.getCause();
            result.put("success", false);
            result.put("exceptionClass", e.getClass().getName());
            result.put("rootCause", root.getClass().getName() + ": " + root.getMessage());
            log.error("=== CREATE POST FAILED ===", e);
            return ResponseEntity.status(500).body(result);
        }
    }

    @GetMapping("/init")
    @Transactional
    public ResponseEntity<Map<String, Object>> initData() {
        Map<String, Object> result = new LinkedHashMap<>();

        try {
            Category category = Category.builder()
                    .name("Lập trình")
                    .slug("lap-trinh-" + System.currentTimeMillis())
                    .description("Thảo luận về lập trình")
                    .sortOrder(true).isActive(true).build();
            category = categoryRepository.save(category);
            result.put("categoryId", category.getId());

            SubForum subForum = SubForum.builder()
                    .category(category)
                    .name("Java")
                    .slug("java-" + System.currentTimeMillis())
                    .description("Thảo luận về Java")
                    .sortOrder(true).isActive(true).build();
            subForum = subForumRepository.save(subForum);
            result.put("subForumId", subForum.getId());

            Post post = new Post();
            post.setSubForum(subForum);
            post.setAuthorId(1L);
            post.setTitle("Test post " + System.currentTimeMillis());
            post.setContent("Nội dung test");
            post.setStatus(PostStatus.APPROVED);
            post.setViewCount(0);
            post.setCommentCount(0);
            post.setShareCount(0);
            post = postRepository.save(post);
            postRepository.flush();
            result.put("postId", post.getId());

            result.put("success", true);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Throwable root = e;
            while (root.getCause() != null) root = root.getCause();
            result.put("success", false);
            result.put("error", root.getClass().getName() + ": " + root.getMessage());
            log.error("=== INIT FAILED ===", e);
            return ResponseEntity.status(500).body(result);
        }
    }
}
