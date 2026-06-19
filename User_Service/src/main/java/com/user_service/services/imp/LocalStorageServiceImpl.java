package com.user_service.services.imp;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.user_service.exception.BusinessException;
import com.user_service.services.StorageService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class LocalStorageServiceImpl implements StorageService {

	@Value("${app.storage.local.path:api/v1/customers/uploads/kyc}")
	private String storagepath;
	
	
	@Override
	public String upload(MultipartFile file, String relativePath) {
		
		try {
		 Path uploadPath = Paths.get(storagepath.trim(), relativePath.trim());
		
		// Create directories if not exists
        Files.createDirectories(uploadPath.getParent());
        
        
        Files.copy(
                file.getInputStream(),
                uploadPath,
                StandardCopyOption.REPLACE_EXISTING
            );

            log.info("[STORAGE] File saved at path={}", uploadPath);
        
            return "/" + storagepath.trim() + "/" + relativePath.trim();
        
		}catch (IOException ex) {
            log.error("[STORAGE] Failed to save file path={} error={}",
                    relativePath, ex.getMessage());
                throw new BusinessException("Failed to store file. Please try again.");
            } 
		
	}

	
	
	@Override
	public void delete(String fileUrl) {
		
		 try {
	            Path path = Paths.get(fileUrl.substring(1));
	            Files.deleteIfExists(path);
	            log.info("[STORAGE] File deleted path={}", fileUrl);
	        } catch (IOException ex) {
	            log.error("[STORAGE] Failed to delete file url={}", fileUrl);
	        }
		
	}
	
	@Override
	public Resource view(String fileUrl) {

	    try {
	        // fileUrl is stored as "/<storagepath>/<customerId>/<fileName>"
	        // Remove leading slash to build a filesystem path
	        Path path = Paths.get(fileUrl.substring(1));

	        UrlResource resource = new UrlResource(path.toUri());

	        if (!resource.exists() || !resource.isReadable()) {
	            throw new RuntimeException("File not found: " + path.toString());
	        }

	        return resource;

	    } catch (Exception e) {
	        log.error("[STORAGE] Unable to load file url={} error={}", fileUrl, e.getMessage());
	        throw new RuntimeException(
	                "Unable to load file", e);
	    }
	}

}