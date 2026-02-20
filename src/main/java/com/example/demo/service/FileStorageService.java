//package com.example.demo.service;
//
//import org.springframework.core.io.Resource;
//import org.springframework.core.io.UrlResource;
//import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.IOException;
//import java.net.MalformedURLException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.nio.file.StandardCopyOption;
//import java.util.UUID;
//
//@Service
//public class FileStorageService {
//
//	private final Path fileStorageLocation;
//
//	public FileStorageService() {
//		this.fileStorageLocation = Paths.get("uploads").toAbsolutePath().normalize();
//		try {
//			Files.createDirectories(this.fileStorageLocation);
//		} catch (Exception ex) {
//			throw new RuntimeException("Could not create upload directory!", ex);
//		}
//	}
//
//	public String storeFile(MultipartFile file, String prefix) throws IOException {
//		String originalFilename = file.getOriginalFilename();
//		String extension = "";
//		if (originalFilename != null && originalFilename.contains(".")) {
//			extension = originalFilename.substring(originalFilename.lastIndexOf("."));
//		}
//
//		String newFilename = prefix + "_" + UUID.randomUUID().toString() + extension;
//		Path targetLocation = this.fileStorageLocation.resolve(newFilename);
//		Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
//
//		return newFilename;
//	}
//
//	public Resource loadFileAsResource(String filename) throws Exception {
//		Path filePath = this.fileStorageLocation.resolve(filename).normalize();
//		Resource resource = new UrlResource(filePath.toUri());
//
//		if (resource.exists()) {
//			return resource;
//		} else {
//			throw new Exception("File not found: " + filename);
//		}
//	}
//
//	public void deleteFile(String filename) throws IOException {
//		Path filePath = this.fileStorageLocation.resolve(filename).normalize();
//		Files.deleteIfExists(filePath);
//	}
//
//	public String getContentType(String filename) throws IOException {
//		Path filePath = this.fileStorageLocation.resolve(filename).normalize();
//		String contentType = Files.probeContentType(filePath);
//		if (contentType == null) {
//			contentType = "application/octet-stream";
//		}
//		return contentType;
//	}
//}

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
