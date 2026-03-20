package com.rikkei.forum.modules.forum.service.service;

import com.rikkei.forum.modules.forum.dto.response.UploadResponse;
import org.springframework.web.multipart.MultipartFile;

public interface IUploadService {
    UploadResponse upload(Long uploaderId, MultipartFile file);
}
