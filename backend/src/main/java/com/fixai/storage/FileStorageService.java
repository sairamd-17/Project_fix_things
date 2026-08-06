package com.fixai.storage;

import com.fixai.exception.BadRequestException;
import com.fixai.exception.FileStorageException;
import com.fixai.exception.ResourceNotFoundException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class FileStorageService {

    @Value("${file.upload-dir:./uploads}")
    private String uploadDirLocation;

    private Path rootLocation;

    private static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024L; // 10 MB
    private static final long MAX_VIDEO_SIZE = 50 * 1024 * 1024L; // 50 MB
    private static final long MAX_AUDIO_SIZE = 50 * 1024 * 1024L; // 50 MB
    private static final long MAX_TEXT_SIZE = 5 * 1024 * 1024L;   // 5 MB

    private static final List<String> ALLOWED_IMAGE_EXTENSIONS = Arrays.asList(".jpg", ".jpeg", ".png");
    private static final List<String> ALLOWED_IMAGE_MIMES = Arrays.asList("image/jpeg", "image/png");

    private static final List<String> ALLOWED_VIDEO_EXTENSIONS = Arrays.asList(".mp4");
    private static final List<String> ALLOWED_VIDEO_MIMES = Arrays.asList("video/mp4");

    private static final List<String> ALLOWED_AUDIO_EXTENSIONS = Arrays.asList(".wav", ".mp3");
    private static final List<String> ALLOWED_AUDIO_MIMES = Arrays.asList("audio/wav", "audio/mpeg", "audio/x-wav", "audio/mp3");

    private static final List<String> ALLOWED_TEXT_EXTENSIONS = Arrays.asList(".txt");
    private static final List<String> ALLOWED_TEXT_MIMES = Arrays.asList("text/plain");

    @PostConstruct
    public void init() {
        try {
            this.rootLocation = Paths.get(uploadDirLocation).toAbsolutePath().normalize();
            Files.createDirectories(this.rootLocation);
        } catch (IOException e) {
            throw new FileStorageException("Could not initialize upload storage location", e);
        }
    }

    public String storeFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Failed to store empty file.");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new BadRequestException("Original filename cannot be null.");
        }

        String sanitizedFilename = StringUtils.cleanPath(originalFilename);
        if (sanitizedFilename.contains("..")) {
            throw new BadRequestException("Cannot store file with relative path outside current directory: " + sanitizedFilename);
        }

        validateFile(file, sanitizedFilename);

        String targetFileName = UUID.randomUUID().toString() + "_" + sanitizedFilename;

        try {
            Path destinationFile = this.rootLocation.resolve(targetFileName).normalize();
            if (!destinationFile.getParent().equals(this.rootLocation)) {
                throw new BadRequestException("Cannot store file outside target directory.");
            }

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

            return "/uploads/" + targetFileName;
        } catch (IOException e) {
            throw new FileStorageException("Failed to store file " + sanitizedFilename, e);
        }
    }

    public void deleteFile(String fileUrl) {
        if (!StringUtils.hasText(fileUrl)) {
            return;
        }

        String filename = fileUrl;
        if (fileUrl.contains("/")) {
            filename = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
        }

        try {
            Path filePath = this.rootLocation.resolve(filename).normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.error("Could not delete file at URL: {}", fileUrl, e);
        }
    }

    public String storeBytes(byte[] bytes, String fileName, String subDir) {
        try {
            Path targetDir = StringUtils.hasText(subDir) ? this.rootLocation.resolve(subDir) : this.rootLocation;
            Files.createDirectories(targetDir);

            String targetFileName = UUID.randomUUID().toString() + "_" + StringUtils.cleanPath(fileName);
            Path destinationFile = targetDir.resolve(targetFileName).normalize();

            Files.write(destinationFile, bytes);

            if (StringUtils.hasText(subDir)) {
                return "/uploads/" + subDir + "/" + targetFileName;
            }
            return "/uploads/" + targetFileName;
        } catch (IOException e) {
            throw new FileStorageException("Failed to store generated PDF report " + fileName, e);
        }
    }

    public byte[] loadFileAsBytes(String fileUrl) {
        if (!StringUtils.hasText(fileUrl)) {
            throw new BadRequestException("File URL cannot be empty");
        }

        String relativePath = fileUrl.startsWith("/uploads/") ? fileUrl.substring("/uploads/".length()) : fileUrl;
        Path filePath = this.rootLocation.resolve(relativePath).normalize();

        if (!Files.exists(filePath)) {
            throw new ResourceNotFoundException("File not found at path: " + relativePath);
        }

        try {
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            throw new FileStorageException("Could not read file at URL: " + fileUrl, e);
        }
    }

    private void validateFile(MultipartFile file, String filename) {
        String lowerFilename = filename.toLowerCase();
        String mimeType = file.getContentType() != null ? file.getContentType().toLowerCase() : "";
        long fileSize = file.getSize();

        boolean isImage = ALLOWED_IMAGE_EXTENSIONS.stream().anyMatch(lowerFilename::endsWith) &&
                ALLOWED_IMAGE_MIMES.contains(mimeType);

        boolean isVideo = ALLOWED_VIDEO_EXTENSIONS.stream().anyMatch(lowerFilename::endsWith) &&
                ALLOWED_VIDEO_MIMES.contains(mimeType);

        boolean isAudio = ALLOWED_AUDIO_EXTENSIONS.stream().anyMatch(lowerFilename::endsWith) &&
                ALLOWED_AUDIO_MIMES.contains(mimeType);

        boolean isText = ALLOWED_TEXT_EXTENSIONS.stream().anyMatch(lowerFilename::endsWith) &&
                ALLOWED_TEXT_MIMES.contains(mimeType);

        if (!isImage && !isVideo && !isAudio && !isText) {
            throw new BadRequestException("File type or extension is not allowed. Allowed types: Images (.jpg, .jpeg, .png), Videos (.mp4), Audio (.wav, .mp3), Text (.txt)");
        }

        if (isImage && fileSize > MAX_IMAGE_SIZE) {
            throw new BadRequestException("Image file size exceeds maximum limit of 10MB");
        }
        if (isVideo && fileSize > MAX_VIDEO_SIZE) {
            throw new BadRequestException("Video file size exceeds maximum limit of 50MB");
        }
        if (isAudio && fileSize > MAX_AUDIO_SIZE) {
            throw new BadRequestException("Audio file size exceeds maximum limit of 50MB");
        }
        if (isText && fileSize > MAX_TEXT_SIZE) {
            throw new BadRequestException("Text file size exceeds maximum limit of 5MB");
        }
    }
}
