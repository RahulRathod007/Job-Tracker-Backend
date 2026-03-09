package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Service
public class FileStorageService {

	private final String uploadDir = System.getProperty("user.dir") + File.separator + "uploads";

	public FileStorageService() {
		File directory = new File(uploadDir);
		if (!directory.exists()) {
			directory.mkdirs();
		}
	}

	public String storeFile(MultipartFile file, String prefix) throws IOException {

		String originalName = file.getOriginalFilename();
		String extension = originalName.substring(originalName.lastIndexOf("."));

		String filename = prefix + "_" + UUID.randomUUID() + extension;

		File destinationFile = new File(uploadDir + File.separator + filename);
		file.transferTo(destinationFile);

		return filename;
	}
}
