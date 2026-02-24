//package com.example.demo.repository;
//
//import java.util.List;
//
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import com.example.demo.model.Job;
//
//public interface JobRepository extends JpaRepository<Job, Integer> {
//	List<Job> findByLocationContainingIgnoreCase(String location);
//}



package com.example.demo.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.demo.model.Job;

public interface JobRepository extends JpaRepository<Job, Integer> {

	// Original — search by location (kept for backward compatibility)
	List<Job> findByLocationContainingIgnoreCase(String location);

	// NEW — search by keyword (title, company, location) + optional jobType filter
	@Query("SELECT j FROM Job j WHERE " +
	       "(:keyword = '' OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
	       " LOWER(j.companyName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
	       " LOWER(j.location) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
	       "AND (:jobType IS NULL OR LOWER(j.jobType) = LOWER(:jobType))")
	List<Job> searchJobs(@Param("keyword") String keyword, @Param("jobType") String jobType);
}