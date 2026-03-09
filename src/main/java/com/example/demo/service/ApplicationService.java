package com.example.demo.service;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.model.Application;
import com.example.demo.model.Job;
import com.example.demo.model.User;
import com.example.demo.repository.ApplicationRepository;
import com.example.demo.repository.JobRepository;
import com.example.demo.repository.UserRepository;

@Service
public class ApplicationService {

	private final ApplicationRepository appRepo;
	private final JobRepository jobRepo;
	private final UserRepository userRepo;
	private final EmailService emailService;   // ← NEW

	public ApplicationService(ApplicationRepository appRepo, JobRepository jobRepo,
	                           UserRepository userRepo, EmailService emailService) {
		this.appRepo       = appRepo;
		this.jobRepo       = jobRepo;
		this.userRepo      = userRepo;
		this.emailService  = emailService;     // ← NEW
	}

	public Application applyJob(Integer jobId, Integer userId) {
		Job job = jobRepo.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found"));
		User user = userRepo.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

		Application app = new Application();
		app.setJob(job);
		app.setJobSeeker(user);
		app.setApplyDate(new Date());
		app.setStatus("APPLIED");

		return appRepo.save(app);
	}

	public List<Application> getUserApplications(Integer userId) {
		return appRepo.findByJobSeekerUserId(userId);
	}

	public List<Application> getJobApplications(Integer jobId) {
		return appRepo.findByJobJobId(jobId);
	}

	// ── Modified: sends email whenever status changes ─────────────
	public Application updateStatus(Integer applicationId, String newStatus) {
		Application app = appRepo.findById(applicationId)
				.orElseThrow(() -> new RuntimeException("Application not found with id: " + applicationId));

		String oldStatus = app.getStatus();
		app.setStatus(newStatus);
		Application saved = appRepo.save(app);

		// Send email only if status actually changed
		if (!newStatus.equalsIgnoreCase(oldStatus)) {
			User   jobSeeker = app.getJobSeeker();
			Job    job       = app.getJob();
			String company   = (job.getCompanyName() != null && !job.getCompanyName().isBlank())
			                   ? job.getCompanyName() : "the employer";

			// @Async — fires in background, does NOT slow down the API response
			emailService.sendStatusUpdateEmail(
				jobSeeker.getEmail(),
				jobSeeker.getName(),
				job.getTitle(),
				company,
				newStatus
			);
		}

		return saved;
	}
}