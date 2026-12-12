package org.jsp.courierandlogistic.user;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

	private Jwt getCurrentJwt() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof Jwt jwt)) {
			throw new IllegalStateException("Authenticated JWT user not found");
		}
		return jwt;
	}

	public UUID getCurrentUserId() {
		Object userIdClaim = getCurrentJwt().getClaim("userId");
		if (userIdClaim == null || userIdClaim.toString().isBlank()) {
			throw new IllegalStateException("userId claim is missing from jwt");
		}
		return UUID.fromString(userIdClaim.toString());
	}

	public UUID generateUserId() {
		return getCurrentUserId();
	}

	public String getCurrentUserEmail() {
		return getCurrentJwt().getSubject();
	}

	public List<String> getCurrentUserRoles() {
		List<String> roles = getCurrentJwt().getClaimAsStringList("roles");
		return roles != null ? roles : List.of();
	}
}
