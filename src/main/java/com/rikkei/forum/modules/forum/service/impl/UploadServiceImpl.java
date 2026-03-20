package com.rikkei.forum.modules.forum.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.forum.dto.response.UploadResponse;
import com.rikkei.forum.modules.forum.model.entity.UploadedFile;
import com.rikkei.forum.modules.forum.repository.UploadedFileRepository;
import com.rikkei.forum.modules.forum.service.service.IUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class UploadServiceImpl implements IUploadService {

    private static final long MAX_FILE_SIZE_BYTES = 50L * 1024L * 1024L;
    private static final Set<String> ALLOWED_RAW_CONTENT_TYPES = Set.of(
            "application/pdf",
            "text/plain",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );

    private final Cloudinary cloudinary;
    private final UploadedFileRepository uploadedFileRepository;

    @Value("${cloudinary.folder:forum/tmp}")
    private String folder;

    @Override
    @Transactional
    public UploadResponse upload(Long uploaderId, MultipartFile file) {
        if (uploaderId == null) {
            throw new ApiException(ErrorCode.INVALID_REQUEST);
        }
        if (file == null || file.isEmpty()) {
            throw new ApiException(ErrorCode.FORUM_UPLOAD_FILE_REQUIRED);
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new ApiException(ErrorCode.FORUM_UPLOAD_FILE_TOO_LARGE);
        }

        String contentType = file.getContentType() == null ? "" : file.getContentType();
        String resourceType = resolveResourceType(contentType);
        if (resourceType == null) {
            throw new ApiException(ErrorCode.FORUM_UPLOAD_FILE_TYPE_NOT_ALLOWED);
        }

        if (cloudinary.config == null || cloudinary.config.cloudName == null || cloudinary.config.cloudName.isBlank()) {
            throw new ApiException(ErrorCode.FORUM_CLOUDINARY_NOT_CONFIGURED);
        }

        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "resource_type", resourceType,
                            "folder", folder,
                            "use_filename", true,
                            "unique_filename", true,
                            "overwrite", false
                    )
            );

            String url = asString(result.get("secure_url"));
            String publicId = asString(result.get("public_id"));
            if (url == null || url.isBlank() || publicId == null || publicId.isBlank()) {
                throw new ApiException(ErrorCode.INTERNAL_ERROR);
            }

            String originalName = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
            UploadedFile uploaded = UploadedFile.builder()
                    .uploaderId(uploaderId)
                    .postId(null)
                    .url(url)
                    .publicId(publicId)
                    .resourceType(resourceType)
                    .originalFileName(originalName)
                    .contentType(contentType.isBlank() ? "application/octet-stream" : contentType)
                    .sizeBytes(file.getSize())
                    .build();

            uploaded = uploadedFileRepository.save(uploaded);

            return UploadResponse.builder()
                    .id(uploaded.getId())
                    .url(uploaded.getUrl())
                    .build();
        } catch (IOException e) {
            log.warn("Upload failed: uploaderId={}, contentType={}, size={}", uploaderId, contentType, file.getSize(), e);
            throw new ApiException(ErrorCode.INTERNAL_ERROR);
        }
    }

    private String resolveResourceType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return null;
        }
        if (contentType.startsWith("image/")) {
            return "image";
        }
        if (contentType.startsWith("video/")) {
            return "video";
        }
        if (ALLOWED_RAW_CONTENT_TYPES.contains(contentType)) {
            return "raw";
        }
        return null;
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}
