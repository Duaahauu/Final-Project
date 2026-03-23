package com.rikkei.forum.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class CloudinaryConfig {

    @Value("${cloudinary.cloud-name:}")
    private String cloudName;

    @Value("${cloudinary.api-key:}")
    private String apiKey;

    @Value("${cloudinary.api-secret:}")
    private String apiSecret;

    @Bean
    public Cloudinary cloudinary() {
        String cloudinaryUrl = System.getenv("CLOUDINARY_URL");
        Cloudinary cloudinary;
        boolean hasEnvUrl = cloudinaryUrl != null && !cloudinaryUrl.isBlank();
        boolean hasProps = cloudName != null && !cloudName.isBlank()
                && apiKey != null && !apiKey.isBlank()
                && apiSecret != null && !apiSecret.isBlank();

        if (hasEnvUrl) {
            log.info("Cloudinary: dùng biến môi trường CLOUDINARY_URL");
            cloudinary = new Cloudinary(cloudinaryUrl);
        } else if (hasProps) {
            log.info("Cloudinary: dùng cấu hình cloudinary.* trong application.yaml");
            cloudinary = new Cloudinary(ObjectUtils.asMap(
                    "cloud_name", cloudName,
                    "api_key", apiKey,
                    "api_secret", apiSecret
            ));
        } else {
            log.warn("Cloudinary: chưa có cấu hình (CLOUDINARY_URL hoặc cloudinary.*), upload sẽ lỗi");
            cloudinary = new Cloudinary();
        }
        cloudinary.config.secure = true;
        String configuredCloudName = cloudinary.config == null ? null : cloudinary.config.cloudName;
        if (configuredCloudName == null || configuredCloudName.isBlank()) {
            log.warn("Cloudinary: cloud_name đang rỗng, upload sẽ báo 'Cloudinary chưa được cấu hình'");
        } else {
            log.info("Cloudinary: cấu hình OK, cloud_name={}", configuredCloudName);
        }
        return cloudinary;
    }
}
