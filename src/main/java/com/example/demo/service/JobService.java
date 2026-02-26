//package com.example.demo.service;
//
//import java.util.Date;
//import java.util.List;
//
//import org.springframework.stereotype.Service;
//
//import com.example.demo.exception.ResourceNotFoundException;
//import com.example.demo.model.Job;
//import com.example.demo.model.User;
//import com.example.demo.repository.JobRepository;
//import com.example.demo.repository.UserRepository;
//
//@Service
//public class JobService {
//
//    private final JobRepository jobRepo;
//    private final UserRepository userRepo;
//
//    // Constructor Injection
//    public JobService(JobRepository jobRepo, UserRepository userRepo) {
//        this.jobRepo = jobRepo;
//        this.userRepo = userRepo;
//    }
//
//    // Post Job
//    public Job postJob(Job job, Integer employerId) {
//
//        User employer = userRepo.findById(employerId)
//                .orElseThrow(() -> new ResourceNotFoundException("Employer not found"));
//
//        job.setEmployer(employer);
//        job.setPostedDate(new Date());
//
//        return jobRepo.save(job);
//    }
//
//    // Get All Jobs
//    public List<Job> getAllJobs() {
//        return jobRepo.findAll();
//    }
//
//    // Original — Search By Location (kept for backward compatibility)
//    public List<Job> searchByLocation(String location) {
//        return jobRepo.findByLocationContainingIgnoreCase(location);
//    }
//
//    // NEW — Search by keyword (title/company/location) + optional jobType filter
//    public List<Job> searchJobs(String keyword, String jobType) {
//        String kw = (keyword == null || keyword.isBlank()) ? "" : keyword.trim();
//        String jt = (jobType == null || jobType.isBlank() || jobType.equalsIgnoreCase("all")) ? null : jobType.trim();
//        return jobRepo.searchJobs(kw, jt);
//    }
//
//    // Update Job — now also saves jobType (NEW)
//    public Job updateJob(Integer id, Job updatedJob) {
//
//        Job job = jobRepo.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
//
//        job.setTitle(updatedJob.getTitle());
//        job.setDescription(updatedJob.getDescription());
//        job.setSalary(updatedJob.getSalary());
//        job.setLocation(updatedJob.getLocation());
//        job.setCompanyName(updatedJob.getCompanyName());
//        job.setJobType(updatedJob.getJobType()); // NEW
//
//        return jobRepo.save(job);
//    }
//
//    // Delete Job
//    public void deleteJob(Integer id) {
//        if (!jobRepo.existsById(id)) {
//            throw new ResourceNotFoundException("Job not found");
//        }
//        jobRepo.deleteById(id);
//    }
//}


package com.example.demo.service;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Job;
import com.example.demo.model.User;
import com.example.demo.repository.JobRepository;
import com.example.demo.repository.UserRepository;

@Service
public class JobService {

    private final JobRepository jobRepo;
    private final UserRepository userRepo;

    public JobService(JobRepository jobRepo, UserRepository userRepo) {
        this.jobRepo = jobRepo;
        this.userRepo = userRepo;
    }

    // Post Job
    public Job postJob(Job job, Integer employerId) {
        User employer = userRepo.findById(employerId)
                .orElseThrow(() -> new ResourceNotFoundException("Employer not found"));
        job.setEmployer(employer);
        job.setPostedDate(new Date());
        return jobRepo.save(job);
    }

    // Get All Jobs
    public List<Job> getAllJobs() {
        return jobRepo.findAll();
    }

    // Search By Location (kept for backward compatibility)
    public List<Job> searchByLocation(String location) {
        return jobRepo.findByLocationContainingIgnoreCase(location);
    }

    // Search by keyword (title, company, location) + optional jobType filter
    public List<Job> searchJobs(String keyword, String jobType) {
        String kw = (keyword == null || keyword.isBlank()) ? "" : keyword.trim();
        String jt = (jobType == null || jobType.isBlank() || jobType.equalsIgnoreCase("all")) ? null : jobType.trim();

        if (kw.isEmpty() && jt == null) {
            return jobRepo.findAll();
        }

        return jobRepo.searchJobs(kw, jt);
    }

    // Update Job — also saves jobType and deadline (NEW)
    public Job updateJob(Integer id, Job updatedJob) {
        Job job = jobRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        job.setTitle(updatedJob.getTitle());
        job.setDescription(updatedJob.getDescription());
        job.setSalary(updatedJob.getSalary());
        job.setLocation(updatedJob.getLocation());
        job.setCompanyName(updatedJob.getCompanyName());
        job.setJobType(updatedJob.getJobType());
        job.setDeadline(updatedJob.getDeadline()); // NEW

        return jobRepo.save(job);
    }

    // Delete Job
    public void deleteJob(Integer id) {
        if (!jobRepo.existsById(id)) {
            throw new ResourceNotFoundException("Job not found");
        }
        jobRepo.deleteById(id);
    }
}