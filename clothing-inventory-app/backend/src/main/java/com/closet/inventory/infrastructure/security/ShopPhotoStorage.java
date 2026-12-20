package com.closet.inventory.infrastructure.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Component
public class ShopPhotoStorage {
    private final Path root;
    public ShopPhotoStorage(@Value("${app.upload-dir:uploads}") String uploadDir) {
        this.root=Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public List<String> save(Long shopId, List<MultipartFile> files) {
        if (files == null || files.isEmpty()) throw new IllegalArgumentException("Choose at least one image");
        if (files.size() > 20) throw new IllegalArgumentException("Choose no more than 20 images at a time");
        for (MultipartFile file : files) {
            if (file.isEmpty()) throw new IllegalArgumentException("One of the selected images is empty");
            if (file.getSize() > 10L*1024*1024) throw new IllegalArgumentException("Each image must be 10 MB or smaller");
            extension(file.getContentType());
        }
        List<String> saved=new ArrayList<>();
        for (MultipartFile file : files) {
            String extension=extension(file.getContentType());
            String name=UUID.randomUUID()+extension;
            Path directory=root.resolve("shops").resolve(shopId.toString()).normalize();
            if (!directory.startsWith(root)) throw new IllegalArgumentException("Invalid shop image destination");
            try {
                Files.createDirectories(directory);
                file.transferTo(directory.resolve(name));
            } catch (IOException ex) { throw new IllegalStateException("Could not save shop image",ex); }
            saved.add("/uploads/shops/"+shopId+"/"+name);
        }
        return saved;
    }

    public void delete(Long shopId, String imageUrl) {
        String prefix="/uploads/shops/"+shopId+"/";
        if (imageUrl==null || !imageUrl.startsWith(prefix)) return;
        String name=imageUrl.substring(prefix.length());
        if (name.contains("/") || name.contains("\\")) return;
        try { Files.deleteIfExists(root.resolve("shops").resolve(shopId.toString()).resolve(name).normalize()); }
        catch (IOException ignored) { }
    }

    private String extension(String contentType) {
        if (contentType==null) throw new IllegalArgumentException("Only image files are accepted");
        return switch(contentType.toLowerCase(Locale.ROOT)) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> throw new IllegalArgumentException("Use JPG, PNG, WEBP, or GIF images");
        };
    }
}
