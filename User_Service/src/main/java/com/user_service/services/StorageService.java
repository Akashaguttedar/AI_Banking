package com.user_service.services;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


public interface StorageService {
	    String upload(MultipartFile file, String path);
	    void   delete(String fileUrl);
	    Resource view(String fileUrl);
}
