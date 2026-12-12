package org.jsp.courierandlogistic;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CorsConfigIntegrationTests {

	private static final String ALLOWED_ORIGIN = "http://localhost:5173";
	private static final String DISALLOWED_ORIGIN = "http://evil-origin.example";

	@Autowired
	private WebApplicationContext context;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(context)
				.apply(springSecurity())
				.build();
	}

	@Test
	void preflightOptionsRequestsAreHandledForPublicAndProtectedEndpoints() throws Exception {
		// Preflight on public endpoint (/user/login)
		mockMvc.perform(options("/user/login")
				.header(HttpHeaders.ORIGIN, ALLOWED_ORIGIN)
				.header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
				.header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Content-Type, Accept, Origin"))
				.andExpect(status().isOk())
				.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, ALLOWED_ORIGIN))
				.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS,
						containsString("POST")))
				.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_MAX_AGE, "3600"));

		// Preflight on protected endpoints for GET, POST, PUT, PATCH, DELETE with Authorization header
		for (String method : new String[] { "GET", "POST", "PUT", "PATCH", "DELETE" }) {
			mockMvc.perform(options("/api/v1/customer")
					.header(HttpHeaders.ORIGIN, ALLOWED_ORIGIN)
					.header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, method)
					.header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS,
							"Authorization, Content-Type, Accept, Origin"))
					.andExpect(status().isOk())
					.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, ALLOWED_ORIGIN))
					.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS,
							containsString(method)))
					.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS,
							containsString("Authorization")))
					.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_MAX_AGE, "3600"))
					.andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS));
		}
	}

	@Test
	void disallowedOriginIsRejectedByCors() throws Exception {
		mockMvc.perform(options("/api/v1/customer")
				.header(HttpHeaders.ORIGIN, DISALLOWED_ORIGIN)
				.header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
				.andExpect(status().isForbidden())
				.andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));

		mockMvc.perform(get("/user/me")
				.header(HttpHeaders.ORIGIN, DISALLOWED_ORIGIN))
				.andExpect(status().isForbidden())
				.andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
	}

	@Test
	void allHttpMethodsWorkWithCorsAndJwtSecurityRemainsEnforced() throws Exception {
		// Unauthenticated request from allowed origin must still return 401 Unauthorized
		mockMvc.perform(get("/api/v1/customer")
				.header(HttpHeaders.ORIGIN, ALLOWED_ORIGIN))
				.andExpect(status().isUnauthorized())
				.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, ALLOWED_ORIGIN));

		// POST: Register bootstrap ADMIN user from React origin
		mockMvc.perform(post("/user/newUser")
				.header(HttpHeaders.ORIGIN, ALLOWED_ORIGIN)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "CORS Admin",
						  "email": "corsadmin@courier.com",
						  "password": "password123",
						  "phoneNumber": "9800000001",
						  "userRole": "ADMIN"
						}
						"""))
				.andExpect(status().isCreated())
				.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, ALLOWED_ORIGIN));

		// POST: Login from React origin and obtain JWT
		MvcResult loginResult = mockMvc.perform(post("/user/login")
				.header(HttpHeaders.ORIGIN, ALLOWED_ORIGIN)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "email": "corsadmin@courier.com",
						  "password": "password123"
						}
						"""))
				.andExpect(status().isOk())
				.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, ALLOWED_ORIGIN))
				.andExpect(jsonPath("$.accessToken").isNotEmpty())
				.andReturn();

		String adminToken = JsonPath.read(loginResult.getResponse().getContentAsString(), "$.accessToken");

		// Register a CUSTOMER user to verify role-based 403 enforcement with CORS
		mockMvc.perform(post("/user/newUser")
				.header(HttpHeaders.ORIGIN, ALLOWED_ORIGIN)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "CORS Customer",
						  "email": "corscust@courier.com",
						  "password": "password123",
						  "phoneNumber": "9800000002"
						}
						"""))
				.andExpect(status().isCreated());

		MvcResult custLoginResult = mockMvc.perform(post("/user/login")
				.header(HttpHeaders.ORIGIN, ALLOWED_ORIGIN)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "email": "corscust@courier.com",
						  "password": "password123"
						}
						"""))
				.andExpect(status().isOk())
				.andReturn();

		String customerToken = JsonPath.read(custLoginResult.getResponse().getContentAsString(), "$.accessToken");

		// GET with JWT from allowed origin
		mockMvc.perform(get("/user/me")
				.header(HttpHeaders.ORIGIN, ALLOWED_ORIGIN)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
				.andExpect(status().isOk())
				.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, ALLOWED_ORIGIN))
				.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS,
						containsString("Authorization")))
				.andExpect(jsonPath("$.email", is("corsadmin@courier.com")));

		// Unauthorized role (CUSTOMER accessing ADMIN endpoint) still returns 403 Forbidden
		mockMvc.perform(get("/user/all")
				.header(HttpHeaders.ORIGIN, ALLOWED_ORIGIN)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + customerToken))
				.andExpect(status().isForbidden())
				.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, ALLOWED_ORIGIN));

		// POST: Create customer with JWT
		MvcResult createCustomerResult = mockMvc.perform(post("/api/v1/customer")
				.header(HttpHeaders.ORIGIN, ALLOWED_ORIGIN)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "Alice Logistics",
						  "email": "alice@example.com",
						  "contact": "9900112233",
						  "address": "100 Main St"
						}
						"""))
				.andExpect(status().isCreated())
				.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, ALLOWED_ORIGIN))
				.andReturn();

		String customerId = JsonPath.read(createCustomerResult.getResponse().getContentAsString(), "$.id");

		// PUT: Update customer with JWT
		mockMvc.perform(put("/api/v1/customer")
				.header(HttpHeaders.ORIGIN, ALLOWED_ORIGIN)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
				.param("id", customerId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "Alice Updated",
						  "email": "alice@example.com",
						  "contact": "9900112233",
						  "address": "200 Oak Ave"
						}
						"""))
				.andExpect(status().isOk())
				.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, ALLOWED_ORIGIN))
				.andExpect(jsonPath("$.name", is("Alice Updated")));

		// PATCH: Partial update customer with JWT
		mockMvc.perform(patch("/api/v1/customer/update/" + customerId)
				.header(HttpHeaders.ORIGIN, ALLOWED_ORIGIN)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "address": "300 Pine Blvd"
						}
						"""))
				.andExpect(status().isOk())
				.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, ALLOWED_ORIGIN))
				.andExpect(jsonPath("$.address", is("300 Pine Blvd")));

		// DELETE: Delete customer with JWT
		mockMvc.perform(delete("/api/v1/customer")
				.header(HttpHeaders.ORIGIN, ALLOWED_ORIGIN)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
				.param("id", customerId))
				.andExpect(status().isOk())
				.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, ALLOWED_ORIGIN));
	}
}
