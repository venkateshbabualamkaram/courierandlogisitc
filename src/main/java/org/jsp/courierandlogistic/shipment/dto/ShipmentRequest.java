package org.jsp.courierandlogistic.shipment.dto;

import java.time.LocalDate;

import java.util.List;
import java.util.UUID;

import org.jsp.courierandlogistic.packageentity.PackageEntity;
import org.jsp.courierandlogistic.payment.Payment;
import org.jsp.courierandlogistic.shipment.Status;
import org.jsp.courierandlogistic.transactionhistory.TrackingHistory;
import org.jsp.courierandlogistic.transactionhistory.dto.TrackingHistoryRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ShipmentRequest(
		@NotBlank(message="source must be present")
		String source,
		@NotBlank(message="destination must be present")
		String destination,
		@NotNull
		@Positive(message="weight must be greater than 0")
		Double weight,
		@NotNull
		LocalDate deliveryDate,
		@NotNull
		Status status,
		@NotNull
		UUID customerId,
		@NotNull
		UUID deliveryAgent,
		@NotNull
		UUID wareHouse,
		@NotNull
		Payment payment,
		@NotNull
		PackageEntity packageEntity,
		@NotNull
		List<@Valid TrackingHistoryRequest> transactionHistory
		) {

}
