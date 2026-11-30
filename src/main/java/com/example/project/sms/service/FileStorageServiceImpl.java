package com.example.project.sms.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

//up-2
@Service
public class FileStorageServiceImpl implements FileStorageService{
    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public String storeFile(MultipartFile file) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if(!Files.exists(uploadPath)){
            Files.createDirectories(uploadPath);
        }
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        String fileExtension="";
        int dotIndex=originalFileName.lastIndexOf(".");
        if(dotIndex>0){
            fileExtension=originalFileName.substring(dotIndex);
        }
        String fileName= UUID.randomUUID()+fileExtension;
        Path targetLoc=uploadPath.resolve(fileName);
        Files.copy(
                file.getInputStream(),
                targetLoc,
                StandardCopyOption.REPLACE_EXISTING
        );
        return fileName;
    }

    @Override
    public Resource loadFileAsResource(String fileName) throws IOException {
        Path uploadPath =Paths.get(uploadDir).toAbsolutePath().normalize();
        Path filePath=uploadPath.resolve(fileName).normalize();
        Resource resource = new UrlResource(filePath.toUri());
        if (resource.exists()&&resource.isReadable()){
            return resource;
        }
        throw  new IOException(
                "File Not found or readable"
        );
    }
}
