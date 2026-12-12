package org.jsp.courierandlogistic.user.dto;

import org.jsp.courierandlogistic.user.UserRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
		
		@NotBlank(message="name is must required")
		String name,
		
		@NotBlank(message="email is must required")
		@Email
		@Size(max=150,message="more than 150 characters")
		String email,
		
		@NotBlank(message="password is must be required")
		@Size(min=8,max=100,message="password must be between 8 and 100 characters")
		String password,
		
		@NotBlank
		@Size(min=10,max=15,message="phone number must be between 10 and 15 characters")
		String phoneNumber,

		UserRole userRole
		) {

}
