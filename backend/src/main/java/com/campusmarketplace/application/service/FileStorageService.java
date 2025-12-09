package com.campusmarketplace.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.*;

/**
 * File Storage Service for handling file uploads to AWS S3
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FileStorageService {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    @Value("${aws.s3.region:us-west-2}")
    private String region;

    @Value("${file.upload.max-size:5242880}") // 5MB default
    private long maxFileSize;

    @Value("${file.upload.allowed-extensions:jpg,jpeg,png,gif,webp}")
    private String allowedExtensions;

    @Value("${file.upload.image.max-width:1920}")
    private int maxImageWidth;

    @Value("${file.upload.image.max-height:1080}")
    private int maxImageHeight;

    @Value("${file.upload.thumbnail.width:300}")
    private int thumbnailWidth;

    @Value("${file.upload.thumbnail.height:300}")
    private int thumbnailHeight;

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/gif",
            "image/webp"
    );

    /**
     * Upload image file to S3
     */
    public String uploadImage(MultipartFile file, String folderPrefix) throws IOException {
        validateImageFile(file);

        String fileName = generateUniqueFileName(file.getOriginalFilename());
        String key = folderPrefix + "/" + fileName;

        // Process and compress image
        byte[] processedImage = processImage(file);

        // Upload to S3
        uploadToS3(key, processedImage, file.getContentType());

        // Return S3 URL
        return getPublicUrl(key);
    }

    /**
     * Upload multiple images
     */
    public List<String> uploadImages(List<MultipartFile> files, String folderPrefix) throws IOException {
        List<String> uploadedUrls = new ArrayList<>();
        
        for (MultipartFile file : files) {
            try {
                String url = uploadImage(file, folderPrefix);
                uploadedUrls.add(url);
            } catch (Exception e) {
                log.error("Failed to upload file: {}", file.getOriginalFilename(), e);
                // Clean up already uploaded files if one fails
                for (String uploadedUrl : uploadedUrls) {
                    try {
                        deleteImage(uploadedUrl);
                    } catch (Exception cleanupEx) {
                        log.error("Failed to cleanup file: {}", uploadedUrl, cleanupEx);
                    }
                }
                throw new IOException("Failed to upload images: " + e.getMessage(), e);
            }
        }
        
        return uploadedUrls;
    }

    /**
     * Upload thumbnail image
     */
    public String uploadThumbnail(MultipartFile file, String folderPrefix) throws IOException {
        validateImageFile(file);

        String fileName = "thumb_" + generateUniqueFileName(file.getOriginalFilename());
        String key = folderPrefix + "/thumbnails/" + fileName;

        // Create thumbnail
        byte[] thumbnail = createThumbnail(file);

        // Upload to S3
        uploadToS3(key, thumbnail, file.getContentType());

        return getPublicUrl(key);
    }

    /**
     * Delete image from S3
     */
    public void deleteImage(String imageUrl) {
        try {
            String key = extractKeyFromUrl(imageUrl);
            
            DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();
            
            s3Client.deleteObject(deleteRequest);
            log.info("Deleted image from S3: {}", key);
        } catch (Exception e) {
            log.error("Failed to delete image: {}", imageUrl, e);
            throw new RuntimeException("Failed to delete image from storage", e);
        }
    }

    /**
     * Delete multiple images
     */
    public void deleteImages(List<String> imageUrls) {
        for (String url : imageUrls) {
            try {
                deleteImage(url);
            } catch (Exception e) {
                log.error("Failed to delete image: {}", url, e);
            }
        }
    }

    /**
     * Generate presigned URL for temporary access
     */
    public String generatePresignedUrl(String imageUrl, Duration duration) {
        try {
            String key = extractKeyFromUrl(imageUrl);
            
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();
            
            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(duration)
                    .getObjectRequest(getObjectRequest)
                    .build();
            
            PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(presignRequest);
            return presignedRequest.url().toString();
        } catch (Exception e) {
            log.error("Failed to generate presigned URL: {}", imageUrl, e);
            throw new RuntimeException("Failed to generate presigned URL", e);
        }
    }

    /**
     * Validate image file
     */
    private void validateImageFile(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException("File size exceeds maximum allowed size of " + 
                    (maxFileSize / 1024 / 1024) + "MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Invalid file type. Allowed types: " + allowedExtensions);
        }

        String extension = FilenameUtils.getExtension(file.getOriginalFilename());
        if (extension == null || !allowedExtensions.contains(extension.toLowerCase())) {
            throw new IllegalArgumentException("Invalid file extension. Allowed: " + allowedExtensions);
        }

        // Verify it's actually an image
        try {
            BufferedImage image = ImageIO.read(file.getInputStream());
            if (image == null) {
                throw new IllegalArgumentException("File is not a valid image");
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid image file", e);
        }
    }

    /**
     * Process and compress image
     */
    private byte[] processImage(MultipartFile file) throws IOException {
        BufferedImage originalImage = ImageIO.read(file.getInputStream());
        
        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        // Resize if image is too large
        if (width > maxImageWidth || height > maxImageHeight) {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            Thumbnails.of(originalImage)
                    .size(maxImageWidth, maxImageHeight)
                    .outputFormat(getOutputFormat(file.getContentType()))
                    .outputQuality(0.85)
                    .toOutputStream(outputStream);
            return outputStream.toByteArray();
        }

        // Just compress if size is acceptable
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Thumbnails.of(originalImage)
                .scale(1.0)
                .outputFormat(getOutputFormat(file.getContentType()))
                .outputQuality(0.85)
                .toOutputStream(outputStream);
        return outputStream.toByteArray();
    }

    /**
     * Create thumbnail
     */
    private byte[] createThumbnail(MultipartFile file) throws IOException {
        BufferedImage originalImage = ImageIO.read(file.getInputStream());
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        
        Thumbnails.of(originalImage)
                .size(thumbnailWidth, thumbnailHeight)
                .outputFormat(getOutputFormat(file.getContentType()))
                .outputQuality(0.75)
                .toOutputStream(outputStream);
        
        return outputStream.toByteArray();
    }

    /**
     * Upload file to S3
     */
    private void uploadToS3(String key, byte[] data, String contentType) {
        try {
            PutObjectRequest putRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(contentType)
                    // ACL removed - bucket policy handles public read access
                    .build();

            s3Client.putObject(putRequest, RequestBody.fromBytes(data));
            log.info("Uploaded file to S3: {}", key);
        } catch (Exception e) {
            log.error("Failed to upload to S3: {}", key, e);
            throw new RuntimeException("Failed to upload file to storage", e);
        }
    }

    /**
     * Generate unique file name
     */
    private String generateUniqueFileName(String originalFilename) {
        String extension = FilenameUtils.getExtension(originalFilename);
        String baseName = FilenameUtils.getBaseName(originalFilename);
        String timestamp = String.valueOf(System.currentTimeMillis());
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        
        return String.format("%s_%s_%s.%s", 
                baseName.replaceAll("[^a-zA-Z0-9]", "_"),
                timestamp,
                uuid,
                extension);
    }

    /**
     * Get public URL for S3 object
     */
    private String getPublicUrl(String key) {
        return String.format("https://%s.s3.%s.amazonaws.com/%s", 
                bucketName, region, key);
    }

    /**
     * Extract S3 key from URL
     */
    private String extractKeyFromUrl(String url) {
        // Handle both formats:
        // https://bucket.s3.region.amazonaws.com/key
        // https://s3.region.amazonaws.com/bucket/key
        
        if (url.contains(bucketName + ".s3")) {
            // Format: https://bucket.s3.region.amazonaws.com/key
            int keyStart = url.indexOf(".amazonaws.com/") + 15;
            return url.substring(keyStart);
        } else if (url.contains("s3") && url.contains(bucketName)) {
            // Format: https://s3.region.amazonaws.com/bucket/key
            int keyStart = url.indexOf(bucketName + "/") + bucketName.length() + 1;
            return url.substring(keyStart);
        }
        
        throw new IllegalArgumentException("Invalid S3 URL format: " + url);
    }

    /**
     * Get output format from content type
     */
    private String getOutputFormat(String contentType) {
        return switch (contentType.toLowerCase()) {
            case "image/png" -> "png";
            case "image/gif" -> "gif";
            case "image/webp" -> "webp";
            default -> "jpg";
        };
    }

    /**
     * Check if bucket exists and is accessible
     */
    public boolean verifyBucketAccess() {
        try {
            HeadBucketRequest headBucketRequest = HeadBucketRequest.builder()
                    .bucket(bucketName)
                    .build();
            s3Client.headBucket(headBucketRequest);
            return true;
        } catch (Exception e) {
            log.error("Cannot access S3 bucket: {}", bucketName, e);
            return false;
        }
    }
}
