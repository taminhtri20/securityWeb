package com.example.securityweb.service;

import com.example.securityweb.entity.FileStorage;
import com.example.securityweb.entity.UserPrincipal;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;

public interface FileStorageService {
    FileStorage saveFile(UserPrincipal userPrincipal, MultipartFile file) throws IOException;
    Resource downloadFile(UserPrincipal userPrincipal, Long id) throws MalformedURLException;
}
