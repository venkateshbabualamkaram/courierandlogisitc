package org.jsp.courierandlogistic.transactionhistory;

import java.util.List;
import java.util.UUID;

import org.jsp.courierandlogistic.shipment.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.validation.constraints.NotNull;

public interface TransactionRepo extends JpaRepository<TrackingHistory,UUID>{

	List<TrackingHistory> findByShipmentTrackingNumber(@NotNull Long trackingNumber);

	List<TrackingHistory> findByStatus(Status status);

}
