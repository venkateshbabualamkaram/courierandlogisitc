package org.jsp.courierandlogistic.user;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

	@Autowired
	private JwtEncoder jwtEncoder;
	
	@Value("${spring.security.jwt.expiration-minutes:60}")
	private Long expirationMinutes;
	
	
	public String generateToken(User user) {
		
		Instant now=Instant.now();
		JwtClaimsSet claims=JwtClaimsSet.builder()
									.issuer("courier-logistic-api")
									.issuedAt(now)
									.expiresAt(now.plus(expirationMinutes,ChronoUnit.MINUTES))
									.subject(user.getEmail())
									.claim("roles", List.of(user.getUserRole().name()))
									.claim("userId", user.getId())
									.build();
		JwsHeader header=JwsHeader.with(MacAlgorithm.HS256)
									.build();
		
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}
	
	public Long getExpirationMinutes() {
		return expirationMinutes*60;
	}
}
