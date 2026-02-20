package com.example.demo.model;

import java.util.Date;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "applications",
       uniqueConstraints = @UniqueConstraint(columnNames = { "job_id", "jobseeker_id" }))
public class Application {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "application_id")
	private Integer applicationId;

	@Temporal(TemporalType.DATE)
	private Date applyDate;

	private String status;

	@ManyToOne
	@JoinColumn(name = "job_id")
	@JsonIgnoreProperties("applications")
	private Job job;

	@ManyToOne
	@JoinColumn(name = "jobseeker_id")
	@JsonIgnoreProperties({ "password", "applications" })
	private User jobSeeker;
}
