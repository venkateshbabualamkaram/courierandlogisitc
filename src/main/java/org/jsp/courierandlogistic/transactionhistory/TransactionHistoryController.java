package org.jsp.courierandlogistic.transactionhistory;

import java.util.List;
import java.util.UUID;

import org.jsp.courierandlogistic.shipment.Status;
import org.jsp.courierandlogistic.transactionhistory.dto.TrackingHistoryRequest;
import org.jsp.courierandlogistic.transactionhistory.dto.TrackingHistoryResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/v1/transaction")
@AllArgsConstructor
public class TransactionHistoryController {
	
	private final TransactionService transactionService;
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'DELIVERY_AGENT')")
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public List<TrackingHistoryResponse> createTransaction(@RequestBody List<@Valid TrackingHistoryRequest> requests) {
		return transactionService.createTransaction(requests);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'DELIVERY_AGENT', 'CUSTOMER')")
	@GetMapping("/id")
	@ResponseStatus(HttpStatus.OK)
	public TrackingHistoryResponse getById(@RequestParam("id") @NotNull UUID id) {
		return transactionService.getByTrackingId(id);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'DELIVERY_AGENT', 'CUSTOMER')")
	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	public List<TrackingHistoryResponse> getAllTrackingHistoryOfShipments(){
		return transactionService.getAllTrackingHistoryShipments();
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'DELIVERY_AGENT', 'CUSTOMER')")
	@GetMapping("/trackingNumber")
	public List<TrackingHistoryResponse> getByTrackingNumber(@RequestParam("trackingNumber") @NotNull Long trackingNumber) {
		return transactionService.getTrackingNumber(trackingNumber);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'DELIVERY_AGENT', 'CUSTOMER')")
	@GetMapping("/status")
	public List<TrackingHistoryResponse> getTrackingHistoryResponsesByStatus(@RequestParam("status") Status status){
		return transactionService.getTrackingHistoryResponseByStatus(status);
	}
}
