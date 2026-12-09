package com.eventplatform.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Service
public class LogoStorageService {
    private static final Set<String> ALLOWED_TYPES = Set.of("image/png", "image/jpeg", "image/webp");
    private final Path root;

    public LogoStorageService(@Value("${app.upload.directory}") String directory) throws IOException {
        this.root = Paths.get(directory).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    public String store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Please select a logo file");
        if (file.getSize() > 5 * 1024 * 1024) throw new IllegalArgumentException("Logo must be 5 MB or smaller");
        if (!ALLOWED_TYPES.contains(file.getContentType())) throw new IllegalArgumentException("Only PNG, JPEG and WEBP logos are allowed");
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID() + "." + (extension == null ? "img" : extension.toLowerCase());
        Path destination = root.resolve(filename).normalize();
        if (!destination.startsWith(root)) throw new IllegalArgumentException("Invalid file name");
        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
        return "/uploads/" + filename;
    }
}
