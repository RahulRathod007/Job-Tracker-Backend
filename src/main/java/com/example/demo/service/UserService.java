package com.example.demo.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;

@Service
public class UserService {

	private final UserRepository userRepo;
	private final PasswordEncoder passwordEncoder;

	public UserService(UserRepository userRepo, PasswordEncoder passwordEncoder) {
		this.userRepo = userRepo;
		this.passwordEncoder = passwordEncoder;
	}

	public User register(User user) {
		if (userRepo.findByEmail(user.getEmail()).isPresent()) {
			throw new IllegalArgumentException("Email already registered.");
		}
		// Hash password before saving
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		return userRepo.save(user);
	}

	public User login(String email, String password) {
		User user = userRepo.findByEmail(email)
				.orElseThrow(() -> new IllegalArgumentException("Invalid email or password."));

		if (!passwordEncoder.matches(password, user.getPassword())) {
			throw new IllegalArgumentException("Invalid email or password.");
		}

		return user;
	}

	public List<User> getAllUsers() {
		return userRepo.findAll();
	}
}
