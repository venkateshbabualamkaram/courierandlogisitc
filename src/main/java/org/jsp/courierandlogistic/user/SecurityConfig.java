package org.jsp.courierandlogistic.user;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import jakarta.servlet.DispatcherType;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	@Value("${spring.security.jwt.secret:courier-and-logistic-default-jwt-secret-key-256-bit-minimum}")
	String secret;
	
	@Bean
	public SecretKey jwtSecretKey() {
		byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
		if (bytes.length < 32) {
			try {
				bytes = MessageDigest.getInstance("SHA-256").digest(bytes);
			} catch (NoSuchAlgorithmException e) {
				throw new IllegalStateException("SHA-256 algorithm unavailable", e);
			}
		}
		return new SecretKeySpec(bytes, "HmacSHA256");
	}
	
	@Bean
	public JwtEncoder jwtEncoder() {
		return new NimbusJwtEncoder(
				new ImmutableSecret<>(jwtSecretKey())
				);
	}
	@Bean
	public JwtDecoder jwtDecoder() {
		return NimbusJwtDecoder.withSecretKey(jwtSecretKey())
								.macAlgorithm(MacAlgorithm.HS256)
								.build();
	}
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	@Bean
	public UserDetailsService userServiceDetails(UserRepository userRepository) {
		
		return email->userRepository.findByEmailIgnoreCase(email)
									.map(user ->User.withUsername(user.getEmail())
													.password(user.getPasswordHash())
													.roles(user.getUserRole().name())
													.disabled(!user.getActive())
													.build()
											)
									.orElseThrow(() ->new UsernameNotFoundException("User not found with email: " + email));
	}
	
	@Bean
	public AuthenticationProvider authenticationProvider(UserDetailsService userDetailsService,PasswordEncoder passwordEncoder) {	
		DaoAuthenticationProvider provider=new DaoAuthenticationProvider(userDetailsService);
		provider.setPasswordEncoder(passwordEncoder);
		return provider;
	}
	
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) {
		return configuration.getAuthenticationManager();
	}
	
	@Bean
	public JwtAuthenticationConverter jwtAuthenticationConverter() {
		
		JwtGrantedAuthoritiesConverter authoritiesConverter=new JwtGrantedAuthoritiesConverter();
		
		authoritiesConverter.setAuthoritiesClaimName("roles");
		authoritiesConverter.setAuthorityPrefix("ROLE_");
		
		JwtAuthenticationConverter authenticationConverter=new JwtAuthenticationConverter();
		authenticationConverter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
		return authenticationConverter;
	}
	
	@Bean
	@Order(1)
	public SecurityFilterChain publicSecurityFilterChain(HttpSecurity http,
			CorsConfigurationSource corsConfigurationSource) throws Exception {
	    http
	        .securityMatcher(
	            "/user/newUser",
	            "/user/login",
	            "/swagger-ui/**",
	            "/swagger-ui.html",
	            "/v3/api-docs/**",
	            "/error"
	        )
	        .cors(cors -> cors.configurationSource(corsConfigurationSource))
	        .csrf(csrf -> csrf.disable())
	        .authorizeHttpRequests(auth -> auth
	            .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
	            .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
	            .anyRequest().permitAll()
	        )
	        .sessionManagement(session ->
	            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
	        );

	    return http.build();
	}

	@Bean
	@Order(2)
	public SecurityFilterChain securityFilterChain(HttpSecurity http,
			CorsConfigurationSource corsConfigurationSource) throws Exception {

	    http
	        .cors(cors -> cors.configurationSource(corsConfigurationSource))
	        .csrf(csrf -> csrf.disable())

	        .authorizeHttpRequests(auth -> auth
	            .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
	            .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

	            // Admin-only user management endpoints
	            .requestMatchers(
	                "/user/admin/**",
	                "/user/all",
	                "/user/*/role",
	                "/user/*/status"
	            ).hasRole("ADMIN")

	            // Remaining endpoints require JWT (fine-grained role rules enforced via @PreAuthorize)
	            .anyRequest().authenticated()
	        )

	        .sessionManagement(session ->
	            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
	        )

	        .oauth2ResourceServer(oauth ->
	            oauth.jwt(jwt ->
	                jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())
	            )
	        );

	    return http.build();
	}
}
