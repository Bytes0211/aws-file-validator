package com.awsproject.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.auth.credentials.ProfileCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.nio.charset.StandardCharsets;

public class S3Service {
    
    private static final Logger logger = LoggerFactory.getLogger(S3Service.class);
    private final S3Client s3Client;

    public S3Service() {
        this.s3Client = S3Client.builder()
                .region(Region.US_EAST_1)
                .credentialsProvider(ProfileCredentialsProvider.create("default"))
                .build();
    }

    public S3Service(Region region) {
        this.s3Client = S3Client.builder()
                .region(region)
                .credentialsProvider(ProfileCredentialsProvider.create("default"))
                .build();
    }

    public S3Service(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    /**
     * Upload file content to S3 bucket
     * 
     * @param bucketName The name of the S3 bucket
     * @param key The object key (file path in bucket)
     * @param content The file content as string
     * @param contentType The MIME type of the content
     * @return true if upload successful, false otherwise
     */
    public boolean uploadFile(String bucketName, String key, String content, String contentType) {
        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(contentType)
                    .build();

            byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
            PutObjectResponse response = s3Client.putObject(
                putObjectRequest, 
                RequestBody.fromBytes(contentBytes)
            );

            logger.info("File uploaded successfully to s3://{}/{} with ETag: {}", 
                bucketName, key, response.eTag());
            return true;

        } catch (S3Exception e) {
            logger.error("Failed to upload file to S3: {}", e.awsErrorDetails().errorMessage());
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error during S3 upload", e);
            return false;
        }
    }

    /**
     * Upload validated file with automatic path generation
     * 
     * @param bucketName The name of the S3 bucket
     * @param fileName Original file name
     * @param content File content
     * @param fileType Type of file (CSV, JSON, etc.)
     * @return S3 key of uploaded file, or null if failed
     */
    public String uploadValidatedFile(String bucketName, String fileName, String content, String fileType) {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String key = String.format("validated/%s/%s_%s", fileType.toLowerCase(), timestamp, fileName);
        
        String contentType = fileType.equalsIgnoreCase("JSON") ? "application/json" : "text/csv";
        
        boolean success = uploadFile(bucketName, key, content, contentType);
        return success ? key : null;
    }

    public void close() {
        if (s3Client != null) {
            s3Client.close();
        }
    }
}
