package org.jsp.courierandlogistic;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CourierandlogisticIntegrationTests {

	@Autowired
	private WebApplicationContext context;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(context)
				.apply(springSecurity())
				.build();
	}

	private String registerAndLogin(String name, String email, String phone, String roleJsonField) throws Exception {
		String rolePart = roleJsonField != null ? ", \"userRole\": \"" + roleJsonField + "\"" : "";
		String registerBody = """
				{
				  "name": "%s",
				  "email": "%s",
				  "password": "password123",
				  "phoneNumber": "%s"%s
				}
				""".formatted(name, email, phone, rolePart);

		mockMvc.perform(post("/user/newUser")
				.contentType(MediaType.APPLICATION_JSON)
				.content(registerBody))
				.andExpect(status().isCreated());

		return login(email, "password123");
	}

	private String createByAdminAndLogin(String adminToken, String name, String email, String phone, String role)
			throws Exception {
		String body = """
				{
				  "name": "%s",
				  "email": "%s",
				  "password": "password123",
				  "phoneNumber": "%s",
				  "userRole": "%s"
				}
				""".formatted(name, email, phone, role);

		mockMvc.perform(post("/user/admin/newUser")
				.header("Authorization", "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.userRole", is(role)));

		return login(email, "password123");
	}

	private String login(String email, String password) throws Exception {
		String loginBody = """
				{
				  "email": "%s",
				  "password": "%s"
				}
				""".formatted(email, password);

		MvcResult result = mockMvc.perform(post("/user/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginBody))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").isNotEmpty())
				.andExpect(jsonPath("$.tokenType", is("Bearer")))
				.andReturn();

		return JsonPath.read(result.getResponse().getContentAsString(), "$.accessToken");
	}

	@Test
	void roleBasedJwtAuthenticationAndUserManagementWork() throws Exception {
		// Unauthenticated request is rejected with 401
		mockMvc.perform(get("/api/v1/customer"))
				.andExpect(status().isUnauthorized());

		// Stale/invalid Bearer header on public /user/newUser and /user/login must NOT return 401
		mockMvc.perform(post("/user/newUser")
				.header("Authorization", "Bearer invalid.stale.token")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "Stale Header User",
						  "email": "stale@courier.com",
						  "password": "password123",
						  "phoneNumber": "9000000099"
						}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.userRole", is("CUSTOMER")));

		mockMvc.perform(post("/user/login")
				.header("Authorization", "Bearer invalid.stale.token")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "email": "stale@courier.com",
						  "password": "password123"
						}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").isNotEmpty());

		// 1. Bootstrap first ADMIN
		String adminToken = registerAndLogin("Admin User", "admin@courier.com", "9000000001", "ADMIN");

		// 2. Public registration defaults to CUSTOMER when userRole is omitted
		String customerToken = registerAndLogin("Customer User", "cust@courier.com", "9000000002", null);

		// 3. Public registration allows additional ADMIN accounts, while staff roles require an ADMIN
		mockMvc.perform(post("/user/newUser")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "Second Admin",
						  "email": "secondadmin@courier.com",
						  "password": "password123",
						  "phoneNumber": "9000000003",
						  "userRole": "ADMIN"
						}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.userRole", is("ADMIN")));

		mockMvc.perform(post("/user/newUser")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "Fake Staff",
						  "email": "fakestaff@courier.com",
						  "password": "password123",
						  "phoneNumber": "9000000004",
						  "userRole": "DELIVERY_AGENT"
						}
						"""))
				.andExpect(status().isConflict());

		// 4. CurrentUserService (/user/me) returns the authenticated user correctly
		mockMvc.perform(get("/user/me")
				.header("Authorization", "Bearer " + customerToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email", is("cust@courier.com")))
				.andExpect(jsonPath("$.userRole", is("CUSTOMER")));

		// 5. ADMIN can create WAREHOUSE_MANAGER and DELIVERY_AGENT
		String managerToken = createByAdminAndLogin(adminToken, "Warehouse Mgr", "mgr@courier.com", "9000000005",
				"WAREHOUSE_MANAGER");
		String agentToken = createByAdminAndLogin(adminToken, "Delivery Agent", "agent@courier.com", "9000000006",
				"DELIVERY_AGENT");

		// 6. Non-ADMIN cannot access /user/all
		mockMvc.perform(get("/user/all")
				.header("Authorization", "Bearer " + managerToken))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/user/all")
				.header("Authorization", "Bearer " + adminToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(6)));

		// 7. Role-based endpoint enforcement
		mockMvc.perform(get("/api/v1/customer")
				.header("Authorization", "Bearer " + customerToken))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/v1/customer")
				.header("Authorization", "Bearer " + agentToken))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/v1/customer")
				.header("Authorization", "Bearer " + managerToken))
				.andExpect(status().isOk());

		mockMvc.perform(post("/api/v1/warehouse")
				.header("Authorization", "Bearer " + managerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "Central Hub",
						  "location": "Bengaluru",
						  "capacity": 5000.0,
						  "contact": "8000000001"
						}
						"""))
				.andExpect(status().isForbidden());

		// 8. Deactivating a user blocks subsequent login
		MvcResult usersResult = mockMvc.perform(get("/user/all")
				.header("Authorization", "Bearer " + adminToken))
				.andExpect(status().isOk())
				.andReturn();
		String custUserId = JsonPath.read(usersResult.getResponse().getContentAsString(),
				"$[?(@.email=='cust@courier.com')].id").toString()
				.replace("[", "").replace("]", "").replace("\"", "");

		mockMvc.perform(patch("/user/" + custUserId + "/status")
				.header("Authorization", "Bearer " + adminToken)
				.param("active", "false"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.active", is(false)));

		mockMvc.perform(post("/user/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "email": "cust@courier.com",
						  "password": "password123"
						}
						"""))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void endToEndCourierWorkflowAndBugFixesWork() throws Exception {
		String adminToken = registerAndLogin("Admin", "admin2@courier.com", "9100000001", "ADMIN");
		String managerToken = createByAdminAndLogin(adminToken, "Manager", "mgr2@courier.com", "9100000002",
				"WAREHOUSE_MANAGER");
		String agentToken = createByAdminAndLogin(adminToken, "Agent", "agent2@courier.com", "9100000003",
				"DELIVERY_AGENT");
		String customerToken = registerAndLogin("Cust", "cust2@courier.com", "9100000004", null);

		// Create Customer as CUSTOMER
		MvcResult customerRes = mockMvc.perform(post("/api/v1/customer")
				.header("Authorization", "Bearer " + customerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "Ravi Kumar",
						  "email": "ravi@example.com",
						  "contact": "9876543210",
						  "address": "12 MG Road, Bengaluru"
						}
						"""))
				.andExpect(status().isCreated())
				.andReturn();
		String customerId = JsonPath.read(customerRes.getResponse().getContentAsString(), "$.id");

		// Patch customer (verifying no System.exit / null bugs)
		mockMvc.perform(patch("/api/v1/customer/update/" + customerId)
				.header("Authorization", "Bearer " + customerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "address": "45 Indiranagar, Bengaluru"
						}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.address", is("45 Indiranagar, Bengaluru")));

		// Create WareHouse as ADMIN
		MvcResult warehouseRes = mockMvc.perform(post("/api/v1/warehouse")
				.header("Authorization", "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "South Hub",
						  "location": "Bengaluru",
						  "capacity": 10000.0,
						  "contact": "8888888881"
						}
						"""))
				.andExpect(status().isCreated())
				.andReturn();
		String warehouseId = JsonPath.read(warehouseRes.getResponse().getContentAsString(), "$.id");

		// Missing warehouse location returns 404 (not NPE 500)
		mockMvc.perform(get("/api/v1/warehouse/location/UnknownCity")
				.header("Authorization", "Bearer " + managerToken))
				.andExpect(status().isNotFound());

		// Create DeliveryAgents with different ratings as WAREHOUSE_MANAGER
		MvcResult agent1Res = mockMvc.perform(post("/api/v1/deliveryagent")
				.header("Authorization", "Bearer " + managerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "Agent Five",
						  "contact": "7777777771",
						  "availability": true,
						  "rating": "FIVE_STAR"
						}
						"""))
				.andExpect(status().isCreated())
				.andReturn();
		String agentId = JsonPath.read(agent1Res.getResponse().getContentAsString(), "$.id");

		mockMvc.perform(post("/api/v1/deliveryagent")
				.header("Authorization", "Bearer " + managerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "Agent Two",
						  "contact": "7777777772",
						  "availability": true,
						  "rating": "TWO_STAR"
						}
						"""))
				.andExpect(status().isCreated());

		// DeliveryAgentController.getDeliveryAgentById (@PathVariable fix)
		mockMvc.perform(get("/api/v1/deliveryagent/" + agentId)
				.header("Authorization", "Bearer " + agentToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name", is("Agent Five")));

		// Rating >= THREE_STAR must return FIVE_STAR and NOT TWO_STAR
		mockMvc.perform(get("/api/v1/deliveryagent/rating/THREE_STAR")
				.header("Authorization", "Bearer " + managerToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].name", hasItem("Agent Five")))
				.andExpect(jsonPath("$[*].name", not(hasItem("Agent Two"))));

		// Create PackageEntity as CUSTOMER
		mockMvc.perform(post("/api/v1/packageentity")
				.header("Authorization", "Bearer " + customerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "packageType": "DOCUMENT",
						  "dimensions": "30x20x5",
						  "frogile": false
						}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.frogile", is(false)));

		// Create Shipment as CUSTOMER (weight 2.0 * 50 + 100 fragile = 200.0)
		MvcResult shipmentRes = mockMvc.perform(post("/api/v1/shipment")
				.header("Authorization", "Bearer " + customerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "source": "Bengaluru",
						  "destination": "Hyderabad",
						  "weight": 2.0,
						  "deliveryDate": "2026-12-10",
						  "status": "ORDER_PLACED",
						  "customerId": "%s",
						  "deliveryAgent": "%s",
						  "wareHouse": "%s",
						  "payment": {
						    "paymentMethod": "ONLINE",
						    "paymentStatus": "SUCCESS"
						  },
						  "packageEntity": {
						    "packageType": "WEIGHTED_THINGS",
						    "dimensions": "40x30x20",
						    "frogile": true
						  },
						  "transactionHistory": [
						    {
						      "location": "Bengaluru Hub",
						      "remarks": "Order booked",
						      "status": "ORDER_PLACED"
						    }
						  ]
						}
						""".formatted(customerId, agentId, warehouseId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.payment.amount", is(200.0)))
				.andExpect(jsonPath("$.trackingNumber").isNumber())
				.andReturn();

		String shipmentId = JsonPath.read(shipmentRes.getResponse().getContentAsString(), "$.id");
		Number trackingNumber = JsonPath.read(shipmentRes.getResponse().getContentAsString(), "$.trackingNumber");

		// ShipmentController.getShipmentById (@PathVariable fix)
		mockMvc.perform(get("/api/v1/shipment/" + shipmentId)
				.header("Authorization", "Bearer " + customerToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.source", is("Bengaluru")));

		// Add standalone TrackingHistory as DELIVERY_AGENT
		mockMvc.perform(post("/api/v1/transaction")
				.header("Authorization", "Bearer " + agentToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						[
						  {
						    "location": "Hyderabad Hub",
						    "remarks": "Reached destination hub",
						    "status": "IN_TRANSIENT",
						    "shipmentId": "%s"
						  }
						]
						""".formatted(shipmentId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$", hasSize(1)));

		// Tracking by trackingNumber returns all history entries as a list
		mockMvc.perform(get("/api/v1/transaction/trackingNumber")
				.header("Authorization", "Bearer " + customerToken)
				.param("trackingNumber", String.valueOf(trackingNumber)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[*].location", hasItems("Bengaluru Hub", "Hyderabad Hub")));

		// Undelivered shipment prevents customer deletion
		mockMvc.perform(delete("/api/v1/customer")
				.header("Authorization", "Bearer " + adminToken)
				.param("id", customerId))
				.andExpect(status().isOk())
				.andExpect(content().string("customer is not delete because of shipments are still exist"));

		// DeliveryAgent marks shipment DELIVERED
		mockMvc.perform(patch("/api/v1/shipment/updateStatusWithId")
				.header("Authorization", "Bearer " + agentToken)
				.param("status", "DELIVERED")
				.param("id", shipmentId))
				.andExpect(status().isOk());

		// Now ADMIN can delete customer cleanly (no FK error, no readOnly transaction error)
		mockMvc.perform(delete("/api/v1/customer")
				.header("Authorization", "Bearer " + adminToken)
				.param("id", customerId))
				.andExpect(status().isOk())
				.andExpect(content().string("customer is deleted because are all delivered"));

		// Shipment remains accessible with null customer without NPE
		mockMvc.perform(get("/api/v1/shipment/" + shipmentId)
				.header("Authorization", "Bearer " + adminToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status", is("DELIVERED")));

		// Admin can delete shipment (@Transactional fix)
		mockMvc.perform(delete("/api/v1/shipment")
				.header("Authorization", "Bearer " + adminToken)
				.param("id", shipmentId))
				.andExpect(status().isOk())
				.andExpect(content().string("shipment deleted successfully"));

		// Pagination & sorting check
		mockMvc.perform(get("/api/v1/shipment/pageAndSorting")
				.header("Authorization", "Bearer " + managerToken)
				.param("pageNumber", "0")
				.param("pageSize", "10")
				.param("fieldName", "source"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(0)));
	}
}
