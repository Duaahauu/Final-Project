package com.rikkei.forum.modules.forum.repository;

import com.rikkei.forum.modules.forum.model.entity.UploadedFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UploadedFileRepository extends JpaRepository<UploadedFile, Long> {
    List<UploadedFile> findByPostIdOrderByCreatedAtDesc(Long postId);
    List<UploadedFile> findByIdInAndUploaderIdAndPostIdIsNull(List<Long> ids, Long uploaderId);
}
