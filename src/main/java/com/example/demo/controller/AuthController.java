package com.example.demo.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.User;
import com.example.demo.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

	private final UserService service;

	@PostMapping("/register")
	public User register(@Valid @RequestBody User user) {
		return service.register(user);
	}

	@PostMapping("/login")
	public User login(@RequestBody User user) {
		return service.login(user.getEmail(), user.getPassword());
	}
}
