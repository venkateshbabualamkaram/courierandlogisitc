package org.jsp.courierandlogistic.user;

import java.util.List;
import java.util.UUID;

import org.jsp.courierandlogistic.exception.BusinessRuleViolationException;
import org.jsp.courierandlogistic.exception.IdNotFoundException;
import org.jsp.courierandlogistic.user.dto.AuthResponse;
import org.jsp.courierandlogistic.user.dto.LoginRequest;
import org.jsp.courierandlogistic.user.dto.RegisterRequest;
import org.jsp.courierandlogistic.user.dto.UserResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.AllArgsConstructor;


@Service
@AllArgsConstructor
public class AuthService {
	
	private final UserRepository userRepo;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final CurrentUserService currentUserService;

	@Transactional
	public UserResponse addUser(RegisterRequest request) {
		UserRole requestedRole = request.userRole() != null ? request.userRole() : UserRole.CUSTOMER;

		if (requestedRole != UserRole.CUSTOMER && requestedRole != UserRole.ADMIN) {
			throw new BusinessRuleViolationException(
					"Public registration only supports CUSTOMER or ADMIN role. Ask an ADMIN to create staff accounts.");
		}

		return createUserWithRole(request, requestedRole);
	}

	@Transactional
	public UserResponse createUserByAdmin(RegisterRequest request) {
		UserRole requestedRole = request.userRole() != null ? request.userRole() : UserRole.CUSTOMER;
		return createUserWithRole(request, requestedRole);
	}

	private UserResponse createUserWithRole(RegisterRequest request, UserRole role) {
		String normalizedEmail = request.email().strip().toLowerCase();
		String normalizedPhone = request.phoneNumber().strip();

		if (userRepo.existsByEmailIgnoreCase(normalizedEmail)) {
			throw new BusinessRuleViolationException("email is already registered");
		}
		if (userRepo.existsByPhoneNumber(normalizedPhone)) {
			throw new BusinessRuleViolationException("phone number is already registered");
		}

		User user = new User();
		user.setName(request.name().strip());
		user.setEmail(normalizedEmail);
		user.setPasswordHash(passwordEncoder.encode(request.password()));
		user.setPhoneNumber(normalizedPhone);
		user.setUserRole(role);
		user.setActive(true);
		User savedUser = userRepo.save(user);
		return mapToResponse(savedUser);
	}

	private UserResponse mapToResponse(User savedUser) {
		
		return new UserResponse(
				savedUser.getId(),
				savedUser.getEmail(),
				savedUser.getUserRole(),
				savedUser.getActive()
				);
	}

	@Transactional(readOnly=true)
	public AuthResponse login(LoginRequest request) {
		String normalizedEmail = request.email().trim().toLowerCase();
		try {
			authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(
							normalizedEmail,
							request.password()
							)
					);
		}catch(AuthenticationException ae) {
			throw new ResponseStatusException(
					HttpStatus.UNAUTHORIZED,
					"Invalid credentials"
					);
		}
		
		User user=userRepo
							.findByEmailIgnoreCase(normalizedEmail)
							.orElseThrow(() ->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials"));
		
		String accessToken=jwtService.generateToken(user);
		return new AuthResponse(
				accessToken,
				"Bearer",
				jwtService.getExpirationMinutes(),
				mapToResponse(user)
				);
	}

	@Transactional(readOnly = true)
	public UserResponse getCurrentUser() {
		UUID userId = currentUserService.getCurrentUserId();
		User user = userRepo.findById(userId)
				.orElseThrow(() -> new IdNotFoundException("User not found for id: " + userId));
		return mapToResponse(user);
	}

	@Transactional(readOnly = true)
	public List<UserResponse> getAllUsers() {
		return userRepo.findAll().stream()
				.map(this::mapToResponse)
				.toList();
	}

	@Transactional
	public UserResponse updateUserRole(UUID id, UserRole role) {
		User user = userRepo.findById(id)
				.orElseThrow(() -> new IdNotFoundException("User not found for id: " + id));
		user.setUserRole(role);
		return mapToResponse(userRepo.save(user));
	}

	@Transactional
	public UserResponse updateUserStatus(UUID id, Boolean active) {
		User user = userRepo.findById(id)
				.orElseThrow(() -> new IdNotFoundException("User not found for id: " + id));
		user.setActive(active);
		return mapToResponse(userRepo.save(user));
	}
}
