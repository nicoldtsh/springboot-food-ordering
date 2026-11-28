package com.bootcamp.food.project_food_ordering.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.bootcamp.food.project_food_ordering.service.ImageStorageService;

@Service
public class ImageStorageServiceImpl implements ImageStorageService {
  private static final Set<String> ALLOWED = Set.of("image/jpeg", "image/png", "image/webp");

  @Value("${app.upload-dir:uploads}")
  private String uploadDir;

  @Override
  public String storeItemImage(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new IllegalArgumentException("請先選擇圖片");
    }
    if (!ALLOWED.contains(file.getContentType())) {
      throw new IllegalArgumentException("只接受 JPG、PNG 或 WEBP");
    }
    String ext = extension(file.getContentType());
    String filename = UUID.randomUUID() + ext;
    try {
      Path dir = Path.of(uploadDir);
      Files.createDirectories(dir);
      Files.write(dir.resolve(filename), file.getBytes());
    } catch (IOException e) {
      throw new IllegalStateException("圖片儲存失敗");
    }
     return "/uploads/" + filename;
  }

  private String extension(String contentType) {
    if ("image/png".equals(contentType)) {
      return ".png";
    }
    if ("image/webp".equals(contentType)) {
      return ".webp";
    }
    return ".jpg";
  }
}
