package org.jsp.courierandlogistic.user;

import java.util.List;
import java.util.UUID;

import org.jsp.courierandlogistic.user.dto.AuthResponse;
import org.jsp.courierandlogistic.user.dto.LoginRequest;
import org.jsp.courierandlogistic.user.dto.RegisterRequest;
import org.jsp.courierandlogistic.user.dto.UserResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;

@RestController
@AllArgsConstructor
@RequestMapping("/user")
public class AuthController {

	private final AuthService authService;
	
	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping("/newUser")
	public UserResponse addUser(@RequestBody @Valid RegisterRequest request) {
		return authService.addUser(request);
	}
	
	@ResponseStatus(HttpStatus.OK)
	@PostMapping("/login")
	public AuthResponse login(@RequestBody @Valid LoginRequest request) {
		return authService.login(request);
	}

	@ResponseStatus(HttpStatus.OK)
	@GetMapping("/me")
	public UserResponse getCurrentUser() {
		return authService.getCurrentUser();
	}

	@PreAuthorize("hasRole('ADMIN')")
	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping("/admin/newUser")
	public UserResponse createUserByAdmin(@RequestBody @Valid RegisterRequest request) {
		return authService.createUserByAdmin(request);
	}

	@PreAuthorize("hasRole('ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	@GetMapping("/all")
	public List<UserResponse> getAllUsers() {
		return authService.getAllUsers();
	}

	@PreAuthorize("hasRole('ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	@PatchMapping("/{id}/role")
	public UserResponse updateUserRole(@PathVariable UUID id, @RequestParam("role") @NotNull UserRole role) {
		return authService.updateUserRole(id, role);
	}

	@PreAuthorize("hasRole('ADMIN')")
	@ResponseStatus(HttpStatus.OK)
	@PatchMapping("/{id}/status")
	public UserResponse updateUserStatus(@PathVariable UUID id, @RequestParam("active") @NotNull Boolean active) {
		return authService.updateUserStatus(id, active);
	}
}