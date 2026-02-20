//package com.example.demo.repository;
//
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import com.example.demo.model.Application;
//
//public interface ApplicationRepository extends JpaRepository<Application, Integer> {
//}


//package com.example.demo.repository;
//
//import org.springframework.data.jpa.repository.JpaRepository;
//import com.example.demo.model.Application;
//import java.util.List;
//
//public interface ApplicationRepository extends JpaRepository<Application, Integer> {
//    
//    List<Application> findByJobSeekerUserId(Integer userId);
//}


package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.Application;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Integer> {

    // Get all applications by a specific jobseeker
    List<Application> findByJobSeekerUserId(Integer userId);

    // Get all applications for a specific job
    List<Application> findByJobJobId(Integer jobId);
}