package com.notevault.NoteVault.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.notevault.NoteVault.dto.RegistrationRequest;
import com.notevault.NoteVault.entity.Role;
import com.notevault.NoteVault.entity.User;
import com.notevault.NoteVault.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public void registerUser(RegistrationRequest request) {

		// 1. Check duplicate email
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new IllegalArgumentException("Email already registered");
		}

		// 2. Check password confirmation
		if (!request.getPassword().equals(request.getConfirmPassword())) {
			throw new IllegalArgumentException("Passwords do not match");
		}

		// 3. Create User object
		User user = new User();

		user.setUsername(request.getUsername());
		user.setEmail(request.getEmail());

		// 4. Encode password
		user.setPassword(passwordEncoder.encode(request.getPassword()));

		// 5. Assign default role
		user.setRole(Role.USER);
		user.setEnabled(true);

		// 6. Save user
		userRepository.save(user);
	}

	public boolean changePassword(String email, String currentPassword, String newPassword, String confirmPassword) {

		// Find logged-in user
		User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));

		// Verify current password
		if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
			throw new IllegalArgumentException("Current password is incorrect");
		}

		// Check new password confirmation
		if (!newPassword.equals(confirmPassword)) {
			throw new IllegalArgumentException("New passwords do not match");
		}

		// Prevent reusing the same password
		if (passwordEncoder.matches(newPassword, user.getPassword())) {
			throw new IllegalArgumentException("New password must be different");
		}

		// Encode and update password
		user.setPassword(passwordEncoder.encode(newPassword));

		userRepository.save(user);

		return true;
	}

}
