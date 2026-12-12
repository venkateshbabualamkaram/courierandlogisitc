package org.jsp.courierandlogistic.transactionhistory;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jsp.courierandlogistic.exception.IdNotFoundException;
import org.jsp.courierandlogistic.shipment.Shipment;
import org.jsp.courierandlogistic.shipment.ShipmentRepo;
import org.jsp.courierandlogistic.shipment.Status;
import org.jsp.courierandlogistic.transactionhistory.dto.TrackingHistoryRequest;
import org.jsp.courierandlogistic.transactionhistory.dto.TrackingHistoryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class TransactionService {
	
	private final TransactionRepo transactionRepo;
	private final ShipmentRepo shipmentRepo;

	@Transactional
	public List<TrackingHistoryResponse> createTransaction(@Valid List<TrackingHistoryRequest> requests) {
		List<TrackingHistory> histories = new ArrayList<>();
		for (TrackingHistoryRequest request : requests) {
			if (request.shipmentId() == null) {
				throw new IllegalArgumentException("shipmentId is required when creating tracking history");
			}
			Shipment shipment = shipmentRepo.findById(request.shipmentId())
					.orElseThrow(() -> new IdNotFoundException("Shipment not found with id: " + request.shipmentId()));

			TrackingHistory transactionHistory = new TrackingHistory();
			transactionHistory.setLocation(request.location().trim());
			transactionHistory.setRemarks(request.remarks().trim());
			transactionHistory.setStatus(request.status());
			transactionHistory.setShipment(shipment);
			histories.add(transactionRepo.save(transactionHistory));
		}
		return histories.stream()
				.map(this::mapToResponse)
				.toList();
	}
	public TrackingHistoryResponse mapToResponse(TrackingHistory history) {
		return new TrackingHistoryResponse(
				history.getId(),
				history.getLocation(),
				history.getRemarks(),
				history.getStatus()
				);
	}
	public TrackingHistoryResponse getByTrackingId(@NotNull UUID id) {
		TrackingHistory trackingHistory=getTrackingHistoryEntityById(id);
		return mapToResponse(trackingHistory);
	}
	private TrackingHistory getTrackingHistoryEntityById(@NotNull UUID id) {
		return transactionRepo.findById(id).orElseThrow(() -> new IdNotFoundException("the record is not found based on the id:"+id));
	}
	
	
	public List<TrackingHistoryResponse> getAllTrackingHistoryShipments() {
		List<TrackingHistory> listOfHistories=transactionRepo.findAll();
		return listOfHistories.stream()
							.map(this::mapToResponse)
							.toList();
	}
	public List<TrackingHistoryResponse> getTrackingNumber(@NotNull Long trackingNumber) {
		List<TrackingHistory> trackingHistories = transactionRepo.findByShipmentTrackingNumber(trackingNumber);
		if (trackingHistories.isEmpty()) {
			throw new IdNotFoundException("No tracking history found for trackingNumber: " + trackingNumber);
		}
		return trackingHistories.stream()
				.map(this::mapToResponse)
				.toList();
	}
	public List<TrackingHistoryResponse> getTrackingHistoryResponseByStatus(Status status) {
		List<TrackingHistory> trackingHistoryByStatus=transactionRepo.findByStatus(status);
		return trackingHistoryByStatus.stream()
										.map(this::mapToResponse)
										.toList();
	}
	
	
}
