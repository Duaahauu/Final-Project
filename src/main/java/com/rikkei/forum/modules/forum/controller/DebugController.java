package com.rikkei.forum.modules.forum.controller;

import com.rikkei.forum.common.enums.PostStatus;
import com.rikkei.forum.modules.forum.Entity.Category;
import com.rikkei.forum.modules.forum.Entity.Post;
import com.rikkei.forum.modules.forum.Entity.SubForum;
import com.rikkei.forum.modules.forum.dto.response.ApiResponse;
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
    public ResponseEntity<ApiResponse<Map<String, Object>>> status() {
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

        return ResponseEntity.ok(ApiResponse.success("DB status", counts));
    }

    /**
     * Tạo post trực tiếp - BẮT MỌI LỖI và trả về chi tiết
     * GET http://localhost:8082/api/debug/create-post?subForumId=1&title=Test
     */
    @GetMapping("/create-post")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> createPostDirect(
            @RequestParam Integer subForumId,
            @RequestParam(defaultValue = "Test Post") String title) {

        Map<String, Object> result = new LinkedHashMap<>();

        try {
            // Step 1: Tìm SubForum
            result.put("step", "1. Finding SubForum id=" + subForumId);
            SubForum subForum = subForumRepository.findById(subForumId).orElse(null);
            if (subForum == null) {
                result.put("error", "SubForum id=" + subForumId + " KHÔNG TỒN TẠI!");
                return ResponseEntity.ok(ApiResponse.error(404, "SubForum not found. Detail: " + result));
            }
            result.put("foundSubForum", subForum.getName());

            // Step 2: Build Post
            result.put("step", "2. Building Post");
            Post post = new Post();
            post.setSubForum(subForum);
            post.setAuthorId(1);
            post.setTitle(title);
            post.setContent("Noi dung test");
            post.setStatus(PostStatus.APPROVED);
            post.setViewCount(0);
            post.setCommentCount(0);
            post.setShareCount(0);
            result.put("builtPost", "OK");

            // Step 3: Save
            result.put("step", "3. Saving Post to DB");
            post = postRepository.save(post);
            postRepository.flush(); // Force flush để bắt lỗi SQL ngay
            result.put("savedPostId", post.getId());
            result.put("success", true);

            return ResponseEntity.ok(ApiResponse.success("Tạo post thành công!", result));

        } catch (Exception e) {
            // Bắt TOÀN BỘ lỗi và trả về chi tiết
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            String stackTrace = sw.toString();

            result.put("success", false);
            result.put("exceptionClass", e.getClass().getName());
            result.put("exceptionMessage", e.getMessage());

            // Lấy root cause
            Throwable root = e;
            while (root.getCause() != null) {
                root = root.getCause();
            }
            result.put("rootCauseClass", root.getClass().getName());
            result.put("rootCauseMessage", root.getMessage());

            // Lấy 5 dòng đầu của stack trace
            String[] lines = stackTrace.split("\n");
            StringBuilder shortTrace = new StringBuilder();
            for (int i = 0; i < Math.min(10, lines.length); i++) {
                shortTrace.append(lines[i]).append("\n");
            }
            result.put("stackTrace", shortTrace.toString());

            log.error("=== CREATE POST FAILED ===", e);

            return ResponseEntity.ok(ApiResponse.error(500, "Lỗi: " + root.getMessage()));
        }
    }

    @GetMapping("/init")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> initData() {
        Map<String, Object> result = new LinkedHashMap<>();

        try {
            Category category = Category.builder()
                    .name("Lập trình")
                    .slug("lap-trinh-" + System.currentTimeMillis())
                    .description("Thảo luận về lập trình")
                    .sortOrder(1)
                    .isActive(true)
                    .build();
            category = categoryRepository.save(category);
            result.put("categoryId", category.getId());

            SubForum subForum = SubForum.builder()
                    .category(category)
                    .name("Java")
                    .slug("java-" + System.currentTimeMillis())
                    .description("Thảo luận về Java")
                    .sortOrder(1)
                    .isActive(true)
                    .build();
            subForum = subForumRepository.save(subForum);
            result.put("subForumId", subForum.getId());

            Post post = new Post();
            post.setSubForum(subForum);
            post.setAuthorId(1);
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
            return ResponseEntity.ok(ApiResponse.success("Seed thành công!", result));

        } catch (Exception e) {
            Throwable root = e;
            while (root.getCause() != null) root = root.getCause();
            result.put("success", false);
            result.put("error", root.getClass().getName() + ": " + root.getMessage());
            log.error("=== INIT FAILED ===", e);
            return ResponseEntity.ok(ApiResponse.error(500, root.getMessage()));
        }
    }
}
