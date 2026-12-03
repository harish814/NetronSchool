package com.school.backoffice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileStorageService {

    @Value("${file.storage.location:./uploads}")
    private String storageLocation;

    @Value("${file.storage.base-url:http://localhost:8080/api/files}")
    private String baseUrl;

    public String storeFile(MultipartFile file, String subDirectory) throws IOException {
        Path directory = Paths.get(storageLocation, subDirectory).toAbsolutePath().normalize();
        Files.createDirectories(directory);

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String storedFilename = UUID.randomUUID().toString() + extension;
        
        Path targetPath = directory.resolve(storedFilename);
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        return baseUrl + "/" + subDirectory + "/" + storedFilename;
    }

    public void deleteFile(String fileUrl) {
        try {
            // Extract path from URL
            String relativePath = fileUrl.replace(baseUrl + "/", "");
            Path filePath = Paths.get(storageLocation, relativePath).toAbsolutePath().normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.warn("Failed to delete file: {}", fileUrl, e);
        }
    }

    public String generateThumbnail(String fileUrl, int width, int height) {
        // In a real implementation, use ImageIO or Thumbnailator to generate thumbnail
        // For now, return the original URL with thumbnail parameters
        return fileUrl + "?thumbnail=true&width=" + width + "&height=" + height;
    }

    public byte[] loadFileAsBytes(String fileUrl) throws IOException {
        String relativePath = fileUrl.replace(baseUrl + "/", "");
        Path filePath = Paths.get(storageLocation, relativePath).toAbsolutePath().normalize();
        return Files.readAllBytes(filePath);
    }
}
