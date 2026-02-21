package com.example.demo.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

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

	public ApplicationService(ApplicationRepository appRepo, JobRepository jobRepo, UserRepository userRepo) {
		this.appRepo = appRepo;
		this.jobRepo = jobRepo;
		this.userRepo = userRepo;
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

	public Application updateStatus(Integer applicationId, String status) {
		Application app = appRepo.findById(applicationId)
				.orElseThrow(() -> new RuntimeException("Application not found with id: " + applicationId));
		app.setStatus(status);
		return appRepo.save(app);
	}
}