//package com.example.demo.controller;
//
//import org.springframework.web.bind.annotation.*;
//
//import com.example.demo.model.Application;
//import com.example.demo.service.ApplicationService;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/applications")
//public class ApplicationController {
//
//	private final ApplicationService applicationService;
//
//	public ApplicationController(ApplicationService applicationService) {
//		this.applicationService = applicationService;
//	}
//
//	// APPLY FOR JOB
//	@PostMapping("/apply/{jobId}/{userId}")
//	public Application applyJob(@PathVariable Integer jobId, @PathVariable Integer userId) {
//		return applicationService.applyJob(jobId, userId);
//	}
//
//	// GET USER APPLICATIONS
//	@GetMapping("/user/{userId}")
//	public List<Application> getUserApplications(@PathVariable Integer userId) {
//		return applicationService.getUserApplications(userId);
//	}
//}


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

    // POST /api/applications/apply/{jobId}/{userId}
    // Jobseeker applies for a job
    @PostMapping("/apply/{jobId}/{userId}")
    public Application applyJob(@PathVariable Integer jobId,
                                @PathVariable Integer userId) {
        return applicationService.applyJob(jobId, userId);
    }

    // GET /api/applications/user/{userId}
    // Get all applications submitted by a jobseeker
    @GetMapping("/user/{userId}")
    public List<Application> getUserApplications(@PathVariable Integer userId) {
        return applicationService.getUserApplications(userId);
    }

    // GET /api/applications/job/{jobId}
    // Employer views all applicants for their job
    @GetMapping("/job/{jobId}")
    public List<Application> getJobApplications(@PathVariable Integer jobId) {
        return applicationService.getJobApplications(jobId);
    }

    // PUT /api/applications/update/{applicationId}
    // Employer updates status: RESUME_VIEWED, SHORTLISTED, INTERVIEW_SCHEDULED, REJECTED, HIRED
    @PutMapping("/update/{applicationId}")
    public ResponseEntity<Application> updateStatus(
            @PathVariable Integer applicationId,
            @RequestBody Map<String, String> body) {

        String status = body.get("status");
        if (status == null || status.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        Application updated = applicationService.updateStatus(applicationId, status);
        return ResponseEntity.ok(updated);
    }
}