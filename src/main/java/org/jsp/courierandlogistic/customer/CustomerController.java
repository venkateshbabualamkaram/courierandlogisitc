package org.jsp.courierandlogistic.customer;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jsp.courierandlogistic.dto.CustomerRequest;
import org.jsp.courierandlogistic.dto.CustomerResponse;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/v1/customer")
@AllArgsConstructor
public class CustomerController {

	private final CustomerService customerService;
	
	@PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping
	public CustomerResponse createCustomer(@RequestBody @Valid CustomerRequest request) {
		return customerService.createCustomer(request);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping("/all")
	public List<CustomerResponse> createAllCustomer(@RequestBody @Valid List<CustomerRequest> customerRequests){
		return customerService.createAllCustomers(customerRequests);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@ResponseStatus(HttpStatus.OK)
	@GetMapping
	public List<CustomerResponse> getAllCustomers(){
		return customerService.getAllCustomers();
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'CUSTOMER')")
	@GetMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	public CustomerResponse getCustomerById(@PathVariable UUID id) {
		return customerService.getCustomerById(id);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'CUSTOMER')")
	@GetMapping("/email/{email}")
	@ResponseStatus(HttpStatus.OK)
	public CustomerResponse getCustomerByEmail(@PathVariable String email) {
		return customerService.getCustomerByEmail(email);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'CUSTOMER')")
	@GetMapping("/contact")
	@ResponseStatus(HttpStatus.OK)
	public CustomerResponse getCustomerByContactNumber(@RequestParam("contact") String contact) {
		return customerService.getCustomerByContactNumber(contact);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@GetMapping("/paginationAndSorting")
	@ResponseStatus(HttpStatus.OK)
	public Page<CustomerResponse> getCustomerByPaginationAndSorting(@RequestParam("pageNumber") Integer pageNumber,@RequestParam("pageSize") Integer pageSize,@RequestParam("fieldName") String fieldName){
		return customerService.getCustomersByPaginationAndSorting(pageNumber,pageSize,fieldName);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
	@PutMapping
	public CustomerResponse updateCustomerById(@RequestParam("id") UUID id,@RequestBody @Valid CustomerRequest request) {
		return customerService.updateCustomerById(id,request);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
	@PatchMapping("/update/{id}")
	public CustomerResponse updateCustomerById(@PathVariable UUID id,@RequestBody Map<String,Object> map) {
		return customerService.updateCustomerById(id, map);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping
	public String deleteCustomerById(@RequestParam("id") UUID customerId) {
		return customerService.deleteCustomerById(customerId);
	}
}
