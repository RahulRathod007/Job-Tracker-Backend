package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.Application;
import com.example.demo.service.ApplicationService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

	private final ApplicationService applicationService;

	public ApplicationController(ApplicationService applicationService) {
		this.applicationService = applicationService;
	}

	@PostMapping("/apply/{jobId}/{userId}")
	public Application applyJob(@PathVariable Integer jobId, @PathVariable Integer userId) {
		return applicationService.applyJob(jobId, userId);
	}

	@GetMapping("/user/{userId}")
	public List<Application> getUserApplications(@PathVariable Integer userId) {
		return applicationService.getUserApplications(userId);
	}

	@GetMapping("/job/{jobId}")
	public List<Application> getJobApplications(@PathVariable Integer jobId) {
		return applicationService.getJobApplications(jobId);
	}

	@PutMapping("/update/{applicationId}")
	public ResponseEntity<Application> updateStatus(@PathVariable Integer applicationId,
			@RequestBody Map<String, String> body) {

		String status = body.get("status");
		if (status == null || status.isBlank()) {
			return ResponseEntity.badRequest().build();
		}

		Application updated = applicationService.updateStatus(applicationId, status);
		return ResponseEntity.ok(updated);
	}
}