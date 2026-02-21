package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.Application;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Integer> {

	List<Application> findByJobSeekerUserId(Integer userId);

	List<Application> findByJobJobId(Integer jobId);
}