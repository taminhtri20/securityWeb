package com.example.securityweb.service.impl;

import com.example.securityweb.entity.FileStorage;
import com.example.securityweb.entity.UserPrincipal;
import com.example.securityweb.exception.FileStorageException;
import com.example.securityweb.repository.FileStorageRepository;
import com.example.securityweb.security.HashUtils;
import com.example.securityweb.service.AuditLogService;
import com.example.securityweb.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class FileStorageServiceImpl implements FileStorageService {

    private final FileStorageRepository fileStorageRepository;

    private final AuditLogService auditLogService;

    @Value("${app.file.storage-path}")
    private String storagePath;

    private String computeSha256(Path path) throws IOException {
        try (InputStream inputStream = Files.newInputStream(path)) {
            return HashUtils.sha256Hex(inputStream);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public FileStorage saveFile(UserPrincipal userPrincipal, MultipartFile file) throws IOException {
        Files.createDirectories(Paths.get(storagePath));

        String fileName = Paths.get(file.getOriginalFilename()).getFileName().toString();
        Path destination = Paths.get(storagePath).resolve(fileName).normalize();

        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

        String sha256 = computeSha256(destination);

        FileStorage entity = FileStorage.builder()
                .fileName(fileName)
                .filePath(destination.toString())
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .sha256(sha256)
                .createdAt(new Date())
                .build();

        FileStorage saved = fileStorageRepository.save(entity);

        auditLogService.log(
                userPrincipal,
                "CREATE",
                "FileStorage",
                String.valueOf(saved.getId()),
                "Tải lên tệp " + saved.getFileName(),
                null
        );
        return saved;
    }

    @Override
    public Resource downloadFile(UserPrincipal userPrincipal, Long id) throws MalformedURLException {
        FileStorage file = fileStorageRepository.findById(id)
                .orElseThrow(() -> new FileStorageException("File not found with id " + id, null));

        Path path = Paths.get(file.getFilePath());
        try {
            String sha256Check = computeSha256(path);
            if (!sha256Check.equals(file.getSha256())) {
                throw new SecurityException("File integrity check failed for file " + file.getFileName());
            }
        } catch (IOException e) {
            throw new FileStorageException("Error verifying file integrity", e);
        }

        auditLogService.log(
                userPrincipal,
                "DOWNLOAD",
                "FileStorage",
                String.valueOf(id),
                "Tải lên tệp " + file.getFileName(),
                null
        );

        return new UrlResource(path.toUri());
    }
}
