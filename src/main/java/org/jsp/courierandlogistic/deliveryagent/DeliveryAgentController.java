package org.jsp.courierandlogistic.deliveryagent;

import java.util.List;
import java.util.UUID;

import org.jsp.courierandlogistic.deliveryagent.dto.DeliveryAgentRequest;
import org.jsp.courierandlogistic.deliveryagent.dto.DeliveryAgentResponse;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/v1/deliveryagent")
@AllArgsConstructor
public class DeliveryAgentController {
	
	private final DeliveryAgentService deliveryService;

	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping
	public DeliveryAgentResponse createDeliveryAgent(@RequestBody @Valid DeliveryAgentRequest request) {
		return deliveryService.createDeliveryService(request);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@PostMapping("/all")
	@ResponseStatus(HttpStatus.CREATED)
	public List<DeliveryAgentResponse> createAllDeliveryAgents(@RequestBody @Valid List<DeliveryAgentRequest> requests){
		return deliveryService.createAllDeliveryAgents(requests);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'DELIVERY_AGENT')")
	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	public List<DeliveryAgentResponse> getAllDeliveryAgents(){
		return deliveryService.getAllDeliveryAgents();
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'DELIVERY_AGENT')")
	@GetMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	public DeliveryAgentResponse getDeliveryAgentById(@PathVariable UUID id) {
		return deliveryService.getDeliveryAgent(id);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'DELIVERY_AGENT')")
	@GetMapping("/contact")
	public DeliveryAgentResponse getDeliveryAgentByContactNumber(@RequestParam("contact") String contact) {
		return deliveryService.getDeliveryAgentContact(contact);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'DELIVERY_AGENT')")
	@GetMapping("/rating/{rating}")
	public List<DeliveryAgentResponse> getDeliveryAgentRatingGreaterThanAValue(@PathVariable Rating rating){
		return deliveryService.getByRatingGreaterThanAValue(rating);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@PutMapping("/{id}")
	public DeliveryAgentResponse updateDeliveryAgentDetails(@RequestBody @Valid DeliveryAgentRequest request,@PathVariable UUID id) {
		return deliveryService.updateDeliveryAgentDetails(request,id);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'DELIVERY_AGENT')")
	@PostMapping("/changeAvailable/{availabilityStatus}/{id}")
	public DeliveryAgentResponse updateAvailabilityStatus(@PathVariable Boolean availabilityStatus,@PathVariable UUID id) {
		return deliveryService.updateAvailabilityStatus(availabilityStatus,id);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'DELIVERY_AGENT')")
	@GetMapping("/sort")
	public List<DeliveryAgentResponse> sortByRating(@RequestParam(defaultValue="ASC") Sort.Direction direction){
		return deliveryService.sortByRating(direction);
	}

	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping
	public String deleteDeliveryAgent(@RequestParam("id") @NotNull UUID deliveryAgentId) {
		return deliveryService.deleteDeliveryAgent(deliveryAgentId);
	}
}
