package org.jsp.courierandlogistic.user.dto;

import java.util.UUID;

import org.jsp.courierandlogistic.user.UserRole;

public record UserResponse(		
		UUID id,
		String email,
		UserRole userRole,
		Boolean active
		) {

}
