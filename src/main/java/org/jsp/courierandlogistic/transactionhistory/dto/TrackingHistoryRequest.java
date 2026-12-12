package org.jsp.courierandlogistic.transactionhistory.dto;

import java.util.UUID;

import org.jsp.courierandlogistic.shipment.Status;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TrackingHistoryRequest(
		
		@NotBlank(message="location must be present")
		String location,
		
		@NotBlank(message="remarks must be present")
		String remarks,
		
		@NotNull
		Status status,

		UUID shipmentId
		
		) {

	public TrackingHistoryRequest(String location, String remarks, Status status) {
		this(location, remarks, status, null);
	}
}
