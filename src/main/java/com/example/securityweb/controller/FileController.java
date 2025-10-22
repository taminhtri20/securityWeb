package com.example.securityweb.controller;

import com.example.securityweb.entity.FileStorage;
import com.example.securityweb.entity.UserPrincipal;
import com.example.securityweb.service.FileStorageService;
import org.springframework.core.io.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    public ResponseEntity<FileStorage> upload(@AuthenticationPrincipal UserPrincipal userPrincipal, @RequestParam("file") MultipartFile file) throws Exception {
        return ResponseEntity.ok(fileStorageService.saveFile(userPrincipal, file));
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@AuthenticationPrincipal UserPrincipal userPrincipal, @PathVariable Long id) throws Exception {
        Resource resource = fileStorageService.downloadFile(userPrincipal, id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + resource.getFilename())
                .body(resource);
    }
}
