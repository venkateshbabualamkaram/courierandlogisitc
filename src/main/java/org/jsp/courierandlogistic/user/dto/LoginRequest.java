package org.jsp.courierandlogistic.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
		
		@NotBlank(message="email is must required")
		@Size(min=5,max=150)
		String email,
		
		@NotBlank(message="password is required")
		@Size(min=8,max=100)
		String password
		
		) {

}
