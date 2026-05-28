package com.example.coursecatalog.service;

import com.example.coursecatalog.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path uploadPath;
    private final Set<String> allowedContentTypes = Set.of("image/jpeg", "image/png");

    public FileStorageService(@Value("${file.upload-dir}") String uploadDir) {
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();

        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new RuntimeException("Không thể tạo thư mục upload: " + uploadPath, e);
        }
    }

    public String storeCourseImage(MultipartFile file, String oldImageUrl) {
        validateImageFile(file);

        if (oldImageUrl != null && !oldImageUrl.isBlank()) {
            deleteFileByUrl(oldImageUrl);
        }

        String originalName = file.getOriginalFilename() == null ? "image" : file.getOriginalFilename();
        String extension = getExtension(originalName);
        String fileName = UUID.randomUUID() + extension;
        Path targetLocation = uploadPath.resolve(fileName);

        try {
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + fileName;
        } catch (IOException e) {
            throw new BadRequestException("Không thể lưu file ảnh.");
        }
    }

    public void deleteFileByUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return;
        }

        String fileName = imageUrl.substring(imageUrl.lastIndexOf('/') + 1);
        Path filePath = uploadPath.resolve(fileName).normalize();

        try {
            if (Files.exists(filePath)) {
                Files.delete(filePath);
            }
        } catch (IOException e) {
            throw new BadRequestException("Không thể xóa file ảnh: " + fileName);
        }
    }

    private void validateImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File ảnh không được để trống.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !allowedContentTypes.contains(contentType)) {
            throw new BadRequestException("Chỉ chấp nhận file ảnh JPG hoặc PNG.");
        }
    }

    private String getExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex == -1) {
            return ".jpg";
        }
        return fileName.substring(dotIndex).toLowerCase();
    }
}
