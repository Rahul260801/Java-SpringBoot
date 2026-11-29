package com.example.project.sms.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

//up-4
public interface FileStorageService {
    String storeFile(MultipartFile file) throws IOException;

}
