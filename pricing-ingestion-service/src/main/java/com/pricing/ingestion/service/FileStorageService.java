package com.pricing.ingestion.service;

import com.pricing.common.exception.FileProcessingException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path basePath;

    public FileStorageService(@Value("${pricing.storage.base-path}") String basePath) throws IOException {
        this.basePath = Path.of(basePath).toAbsolutePath().normalize();
        Files.createDirectories(this.basePath);
        if (!Files.isDirectory(this.basePath) || !Files.isWritable(this.basePath)) {
            throw new IllegalStateException("Configured storage directory is not writable: " + this.basePath);
        }
    }

    public String store(MultipartFile file, UUID fileId) {
        try {
            String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "upload.csv";
            Path target = basePath.resolve(fileId + "_" + sanitize(original)).normalize();
            if (!target.startsWith(basePath)) {
                throw new FileProcessingException("Invalid storage path for uploaded file");
            }
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return target.toString();
        } catch (IOException ex) {
            throw new FileProcessingException("Failed to store uploaded file", ex);
        }
    }

    public InputStream open(String storagePath) throws IOException {
        return Files.newInputStream(Path.of(storagePath));
    }

    public void delete(String storagePath) {
        try {
            Files.deleteIfExists(Path.of(storagePath));
        } catch (IOException ex) {
            throw new FileProcessingException("Failed to delete stored file", ex);
        }
    }

    private String sanitize(String name) {
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
