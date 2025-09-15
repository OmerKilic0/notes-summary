package com.omer.notes.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.omer.notes.dto.AuthRequest;
import com.omer.notes.dto.AuthResponse;
import com.omer.notes.model.Role;
import com.omer.notes.model.User;
import com.omer.notes.repository.UserRepository;
import com.omer.notes.service.JwtService;

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
	}

	@PostMapping("/signup")
	public ResponseEntity<AuthResponse> signup(@RequestBody AuthRequest request) {
		if (userRepository.findByEmail(request.getEmail()).isPresent()) {
			return ResponseEntity.badRequest().build();
		}

		User u = new User();
		u.setEmail(request.getEmail());
		u.setPassword(passwordEncoder.encode(request.getPassword()));
		u.setRole(Role.AGENT);
		userRepository.save(u);

		String token = jwtService.generateToken(u);
		return ResponseEntity.ok(new AuthResponse(token));
	}

	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
		User u = userRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new RuntimeException("Invalid credentials"));

		if (!passwordEncoder.matches(request.getPassword(), u.getPassword())) {
			return ResponseEntity.status(401).build();
		}

		String token = jwtService.generateToken(u);
		return ResponseEntity.ok(new AuthResponse(token));
	}
	
//	@PostMapping("/init-admin")
//	public ResponseEntity<String> initAdmin() {
//	    if (userRepository.findByRole(Role.ADMIN).isPresent()) {
//	        return ResponseEntity.badRequest().body("Admin zaten mevcut");
//	    }
//
//	    User admin = new User();
//	    admin.setEmail("admin@gmail.com");
//	    admin.setPassword(passwordEncoder.encode("123456"));
//	    admin.setRole(Role.ADMIN);
//
//	    userRepository.save(admin);
//
//	    return ResponseEntity.ok("Admin başarıyla oluşturuldu");
//	}
}