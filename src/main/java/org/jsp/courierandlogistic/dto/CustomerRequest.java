package org.jsp.courierandlogistic.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerRequest(
		
		@NotBlank(message="name must be passed")
		String name,
		
		@NotBlank(message="email must be passed")
		@Email(message="email is invalid")
		@Size(max=150,message="email doesnot contain 150 characters")
		String email,
		
		@NotBlank(message="contact must be passed")
		@Size(min=10,max=10,message="contact must be 10 characters")
		String contact,
		
		@NotBlank(message="address must be passed")
		String address
		) {

}
