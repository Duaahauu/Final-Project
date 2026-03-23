package com.rikkei.forum.modules.forum;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rikkei.forum.common.enums.PostStatus;
import com.rikkei.forum.modules.forum.dto.request.PostUpdateRequest;
import com.rikkei.forum.modules.forum.model.entity.Category;
import com.rikkei.forum.modules.forum.model.entity.Post;
import com.rikkei.forum.modules.forum.model.entity.SubForum;
import com.rikkei.forum.modules.forum.repository.CategoryRepository;
import com.rikkei.forum.modules.forum.repository.PostRepository;
import com.rikkei.forum.modules.forum.repository.SubForumRepository;
import com.rikkei.forum.modules.forum.repository.UploadedFileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driverClassName=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "jwt.secret=0123456789012345678901234567890123456789",
        "jwt.access-token-expiration=3600000",
        "jwt.refresh-token-expiration=2592000000",
        "jwt.issuer=test"
})
@AutoConfigureMockMvc
class PostEditTests {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    CategoryRepository categoryRepository;

    @Autowired
    SubForumRepository subForumRepository;

    @Autowired
    PostRepository postRepository;

    @Autowired
    UploadedFileRepository uploadedFileRepository;

    @BeforeEach
    void setUp() {
        uploadedFileRepository.deleteAll();
        postRepository.deleteAll();
        subForumRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Test
    void authorCanEditPost() throws Exception {
        Post post = createPost(1L);

        PostUpdateRequest request = PostUpdateRequest.builder()
                .title("Tiêu đề mới")
                .content("Nội dung mới")
                .tags("java,spring")
                .uploadIds(List.of())
                .build();

        var authToken = new UsernamePasswordAuthenticationToken(
                1L,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        mockMvc.perform(
                        put("/posts/{id}", post.getId())
                                .with(authentication(authToken))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(post.getId()))
                .andExpect(jsonPath("$.title").value("Tiêu đề mới"))
                .andExpect(jsonPath("$.content").value("Nội dung mới"))
                .andExpect(jsonPath("$.tags").value("java,spring"))
                .andExpect(jsonPath("$.status").value(PostStatus.PENDING.name()));

        Post updated = postRepository.findById(post.getId()).orElseThrow();
        assertThat(updated.getTitle()).isEqualTo("Tiêu đề mới");
        assertThat(updated.getContent()).isEqualTo("Nội dung mới");
        assertThat(updated.getTags()).isEqualTo("java,spring");
        assertThat(updated.getStatus()).isEqualTo(PostStatus.PENDING);
    }

    @Test
    void nonModeratorCannotEditOthersPost() throws Exception {
        Post post = createPost(1L);

        PostUpdateRequest request = PostUpdateRequest.builder()
                .title("Tiêu đề mới")
                .content("Nội dung mới")
                .tags("tag")
                .uploadIds(List.of())
                .build();

        var authToken = new UsernamePasswordAuthenticationToken(
                2L,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        mockMvc.perform(
                        put("/posts/{id}", post.getId())
                                .with(authentication(authToken))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Bạn không có quyền truy cập"));
    }

    @Test
    void blankTitleReturnsValidationError() throws Exception {
        Post post = createPost(1L);

        PostUpdateRequest request = PostUpdateRequest.builder()
                .title(" ")
                .content("Nội dung mới")
                .tags("tag")
                .uploadIds(List.of())
                .build();

        var authToken = new UsernamePasswordAuthenticationToken(
                1L,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        mockMvc.perform(
                        put("/posts/{id}", post.getId())
                                .with(authentication(authToken))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.title").value("Tiêu đề không được để trống"));
    }

    private Post createPost(Long authorId) {
        Category category = categoryRepository.save(Category.builder()
                .name("Category")
                .slug("category")
                .build());

        SubForum subForum = subForumRepository.save(SubForum.builder()
                .category(category)
                .name("SubForum")
                .slug("subforum")
                .isActive(true)
                .build());

        return postRepository.save(Post.builder()
                .subForum(subForum)
                .authorId(authorId)
                .title("Tiêu đề cũ")
                .content("Nội dung cũ")
                .status(PostStatus.PENDING)
                .build());
    }
}
