package com.dv16888.www.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;

import io.minio.MinioClient;

@Configuration
public class MinioConfig {
	@Value("${minio.endpoint}")
	private String endpoint;

	@Value("${minio.access-key}")
	private String accessKey;

	@Value("${minio.secret-key}")
	private String secretKey;

	@Bean
    public MinioClient minioClient() {
        try {
            return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
        } catch (Exception e) {
            throw new RuntimeException("Error initializing MinioClient: " + e.getMessage(), e);
        }
    }

}
