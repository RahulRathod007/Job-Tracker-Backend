//package com.example.demo.model;
//
//import jakarta.persistence.*;
//import jakarta.validation.constraints.NotBlank;
//import jakarta.validation.constraints.Positive;
//import lombok.*;
//import java.util.Date;
//import java.util.List;
//import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
//
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Entity
//@Table(name = "jobs")
//public class Job {
//
//	@Id
//	@GeneratedValue(strategy = GenerationType.IDENTITY)
//	@Column(name = "job_id")
//	private Integer jobId;
//
//	@NotBlank(message = "Job title is required")
//	private String title;
//
//	@Column(columnDefinition = "TEXT")
//	private String description;
//
//	@Positive(message = "Salary must be positive")
//	private Double salary;
//
//	@NotBlank(message = "Location is required")
//	private String location;
//
//	@Column(name = "company_name")
//	private String companyName;
//
//	// NEW — Job Type: Full Time, Part Time, Internship, Remote, Contract
//	@Column(name = "job_type")
//	private String jobType;
//
//	@Temporal(TemporalType.DATE)
//	@Column(name = "posted_date")
//	private Date postedDate;
//
//	@ManyToOne
//	@JoinColumn(name = "employer_id")
//	@JsonIgnoreProperties({ "password", "applications" })
//	private User employer;
//
//	@OneToMany(mappedBy = "job", cascade = CascadeType.ALL)
//	@JsonIgnoreProperties("job")
//	private List<Application> applications;
//}


package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.*;
import java.util.Date;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "jobs")
public class Job {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "job_id")
	private Integer jobId;

	@NotBlank(message = "Job title is required")
	private String title;

	@Column(columnDefinition = "TEXT")
	private String description;

	@Positive(message = "Salary must be positive")
	private Double salary;

	@NotBlank(message = "Location is required")
	private String location;

	@Column(name = "company_name")
	private String companyName;

	// Job Type — Full Time, Part Time, Internship, Remote, Contract
	@Column(name = "job_type")
	private String jobType;

	@Temporal(TemporalType.DATE)
	@Column(name = "posted_date")
	private Date postedDate;

	// NEW — Application Deadline
	@Temporal(TemporalType.DATE)
	@Column(name = "deadline")
	private Date deadline;

	@ManyToOne
	@JoinColumn(name = "employer_id")
	@JsonIgnoreProperties({ "password", "applications" })
	private User employer;

	@OneToMany(mappedBy = "job", cascade = CascadeType.ALL)
	@JsonIgnoreProperties("job")
	private List<Application> applications;
}