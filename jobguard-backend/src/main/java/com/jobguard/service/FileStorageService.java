package com.jobguard.service;

import com.jobguard.exception.BadRequestException;
import com.jobguard.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** Stores uploads on local disk under random names. Original names are only kept as display text. */
@Service
public class FileStorageService {
    public static final Set<String> RESUME_TYPES = Set.of("pdf", "doc", "docx");
    public static final Set<String> DOCUMENT_TYPES = Set.of("pdf", "png", "jpg", "jpeg");

    private final Path root;

    public FileStorageService(@Value("${jobguard.upload-dir:uploads}") String dir) throws IOException {
        this.root = Path.of(dir).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    /** @return the stored (random) file name */
    public String store(MultipartFile file, Set<String> allowedExtensions) {
        if (file == null || file.isEmpty()) throw new BadRequestException("Please choose a file to upload.");
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        int dot = original.lastIndexOf('.');
        String ext = dot < 0 ? "" : original.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!allowedExtensions.contains(ext)) {
            throw new BadRequestException("Unsupported file type. Allowed: " + String.join(", ", allowedExtensions));
        }
        String stored = UUID.randomUUID() + "." + ext;
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, root.resolve(stored), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Could not store file", e);
        }
        return stored;
    }

    public Resource load(String storedName) {
        try {
            Path p = root.resolve(storedName).normalize();
            if (!p.startsWith(root) || !Files.exists(p)) throw new ResourceNotFoundException("File not found");
            return new UrlResource(p.toUri());
        } catch (java.net.MalformedURLException e) {
            throw new ResourceNotFoundException("File not found");
        }
    }

    public void deleteQuietly(String storedName) {
        if (storedName == null) return;
        try { Files.deleteIfExists(root.resolve(storedName).normalize()); } catch (IOException ignored) { }
    }
}
