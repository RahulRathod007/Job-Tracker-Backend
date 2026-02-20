package com.example.demo.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.Job;
import com.example.demo.service.JobService;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

	private final JobService jobService;

	public JobController(JobService jobService) {
		this.jobService = jobService;
	}

	// POST JOB
	@PostMapping("/post/{employerId}")
	public Job postJob(@Valid @RequestBody Job job, @PathVariable Integer employerId) {
		return jobService.postJob(job, employerId);
	}

	// GET ALL JOBS
	@GetMapping("/all")
	public List<Job> getAllJobs() {
		return jobService.getAllJobs();
	}

	// SEARCH JOB BY LOCATION
	@GetMapping("/search/{location}")
	public List<Job> searchByLocation(@PathVariable String location) {
		return jobService.searchByLocation(location);
	}

	// UPDATE JOB
	@PutMapping("/update/{id}")
	public Job updateJob(@PathVariable Integer id, @Valid @RequestBody Job job) {
		return jobService.updateJob(id, job);
	}

	// DELETE JOB
	@DeleteMapping("/delete/{id}")
	public String deleteJob(@PathVariable Integer id) {
		jobService.deleteJob(id);
		return "Job Deleted Successfully";
	}
}
