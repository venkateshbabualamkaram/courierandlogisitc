package org.jsp.courierandlogistic.shipment;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.jsp.courierandlogistic.shipment.dto.ShipmentRequest;
import org.jsp.courierandlogistic.shipment.dto.ShipmentResponse;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/v1/shipment")
@AllArgsConstructor
public class ShipmentController {	
	private final ShipmentService shipmentService;

	@PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ShipmentResponse createShipment(@RequestBody @Valid ShipmentRequest request) {
		return shipmentService.createShipment(request);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	public List<ShipmentResponse> getAllShipments() {
		return shipmentService.getAllShipments();
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'DELIVERY_AGENT', 'CUSTOMER')")
	@GetMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	public ShipmentResponse getShipmentById(@PathVariable @NotNull UUID id) {
		return shipmentService.getShipmentById(id);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'DELIVERY_AGENT', 'CUSTOMER')")
	@GetMapping("/trackingNumber/{trackingNumber}")
	@ResponseStatus(HttpStatus.OK)
	public ShipmentResponse getShipmentByTrackingNumber(@PathVariable @NotNull Long trackingNumber) {
		return shipmentService.getShipmentByTrackingNumber(trackingNumber);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'CUSTOMER')")
	@GetMapping("/customerId")
	@ResponseStatus(HttpStatus.OK)
	public List<ShipmentResponse> getShipmentsByCustomerId(@RequestParam("customerId") @NotNull UUID customerId){
		return shipmentService.getShipmentsByCustomerId(customerId);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'DELIVERY_AGENT')")
	@GetMapping("/deliveryAgent")
	@ResponseStatus(HttpStatus.OK)
	public List<ShipmentResponse> getShipmentsByDeliveryAgentId(
			@RequestParam(value = "deliveryAgentId", required = false) UUID deliveryAgentId,
			@RequestParam(value = "delievryAgent", required = false) UUID legacyDeliveryAgentId){
		UUID resolvedId = deliveryAgentId != null ? deliveryAgentId : legacyDeliveryAgentId;
		if (resolvedId == null) {
			throw new IllegalArgumentException("deliveryAgentId request parameter is required");
		}
		return shipmentService.getShipmentsByDeliveryAgentId(resolvedId);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@GetMapping("/sourceAndDestination")
	@ResponseStatus(HttpStatus.OK)
	public List<ShipmentResponse> getShipmentBySourceAndDestination(@RequestParam("source") @NotNull String source,@RequestParam("destination") @NotNull String destination){
		return shipmentService.getShipmentBySourceAndDestination(source,destination);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@GetMapping("/date/deliveryDate")
	@ResponseStatus(HttpStatus.OK)
	public List<ShipmentResponse> getByDeliveryDate(@RequestParam("deliveryDate") LocalDate deliveryDate){
		return shipmentService.getByDeliveryDate(deliveryDate);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@GetMapping("/pageAndSorting")
	@ResponseStatus(HttpStatus.OK)
	public Page<ShipmentResponse> getDataPaginationAndSorting(
			@RequestParam("pageNumber") Integer pageNumber,
			@RequestParam(value = "pageSize", required = false) Integer pageSize,
			@RequestParam(value = "pagesize", required = false) Integer legacyPageSize,
			@RequestParam("fieldName") String fieldName){
		Integer resolvedSize = pageSize != null ? pageSize : legacyPageSize;
		if (resolvedSize == null) {
			throw new IllegalArgumentException("pageSize request parameter is required");
		}
		return shipmentService.getDataPaginationAndSorting(pageNumber, resolvedSize, fieldName);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'DELIVERY_AGENT')")
	@RequestMapping(value="/updateStatusWithId", method={RequestMethod.PATCH, RequestMethod.GET})
	@ResponseStatus(HttpStatus.OK)
	public String updateStatusWithid(@RequestParam("status") Status status,@RequestParam("id") UUID id) {
		return shipmentService.updateStatusWithId(status,id);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@RequestMapping(value="/assigndeliveryagent", method={RequestMethod.PATCH, RequestMethod.GET})
	@ResponseStatus(HttpStatus.OK)
	public String assignDeliveryStatus(@RequestParam("shipmentId") @NotNull UUID shipmentId,@RequestParam("agentId") @NotNull UUID agentId) {
		return shipmentService.assignDeliveryStatus(shipmentId,agentId);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@RequestMapping(value="/assignwareHouse", method={RequestMethod.PATCH, RequestMethod.GET})
	@ResponseStatus(HttpStatus.OK)
	public String assignWareHouse(@RequestParam("shipmentId") @NotNull UUID shipmentId,@RequestParam("wareHouseId") @NotNull UUID wareHouseId) {
		return shipmentService.assignWareHouse(shipmentId,wareHouseId);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping
	@ResponseStatus(HttpStatus.OK)
	public String deleteShipment(@RequestParam("id") UUID shipmentId) {
		return shipmentService.deleteShipment(shipmentId);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER')")
	@GetMapping("/status")
	@ResponseStatus(HttpStatus.OK)
	public List<ShipmentResponse> getShipmentWithStatus(@RequestParam("status") @NotNull Status status){
		return shipmentService.getShipmentWithStatus(status);
	}
}
