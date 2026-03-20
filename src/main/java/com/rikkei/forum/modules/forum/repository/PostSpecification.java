package com.rikkei.forum.modules.forum.repository;

import com.rikkei.forum.common.enums.PostStatus;
import com.rikkei.forum.modules.forum.dto.request.PostFilterRequest;
import com.rikkei.forum.modules.forum.model.entity.Post;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class PostSpecification {

    public static Specification<Post> filter(PostFilterRequest req) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Chỉ fetch associations khi là data query, bỏ qua ở count query
            if (query != null && !Long.class.equals(query.getResultType())) {
                root.fetch("subForum", JoinType.LEFT).fetch("category", JoinType.LEFT);
                query.distinct(true);
            }

            // Base: chỉ lấy post chưa bị xóa và không bị ẩn
            predicates.add(cb.isNull(root.get("deletedAt")));
            predicates.add(cb.notEqual(root.get("status"), PostStatus.HIDDEN));

            if (req.getContent() != null && !req.getContent().isBlank()) {
                String pattern = "%" + req.getContent().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("content")), pattern));
            }

            if (req.getStatus() != null && !req.getStatus().isBlank()) {
                predicates.add(cb.equal(root.get("status"),
                        PostStatus.valueOf(req.getStatus().toUpperCase())));
            }

            if (req.getAuthorId() != null) {
                predicates.add(cb.equal(root.get("authorId"), req.getAuthorId()));
            }

            if (req.getSubForumId() != null) {
                predicates.add(cb.equal(root.get("subForum").get("id"), req.getSubForumId()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}