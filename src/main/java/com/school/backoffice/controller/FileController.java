package com.school.backoffice.controller;

import com.school.backoffice.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FileController {
    private final FileStorageService fileStorageService;

    @Value("${file.storage.location:./uploads}")
    private String storageLocation;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file, @RequestParam(required = false) String subDirectory) throws IOException {
        String fileUrl = fileStorageService.storeFile(file, subDirectory != null ? subDirectory : "general");
        return ResponseEntity.ok(fileUrl);
    }

    @GetMapping("/{subDirectory}/{filename:.+}")
    public ResponseEntity<Resource> serveFile(@PathVariable String subDirectory, @PathVariable String filename) {
        try {
            Path filePath = Paths.get(storageLocation, subDirectory, filename).toAbsolutePath().normalize();
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists() && resource.isReadable()) {
                String contentType = Files.probeContentType(filePath);
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType != null ? contentType : "application/octet-stream"))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException | IOException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{subDirectory}/{filename:.+}")
    public ResponseEntity<Void> deleteFile(@PathVariable String subDirectory, @PathVariable String filename) {
        try {
            Path filePath = Paths.get(storageLocation, subDirectory, filename).toAbsolutePath().normalize();
            Files.deleteIfExists(filePath);
            return ResponseEntity.noContent().build();
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
