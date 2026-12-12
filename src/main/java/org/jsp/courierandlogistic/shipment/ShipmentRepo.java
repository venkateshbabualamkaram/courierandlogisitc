package org.jsp.courierandlogistic.shipment;

import java.time.LocalDate;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.jsp.courierandlogistic.shipment.dto.ShipmentResponse;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.validation.constraints.NotNull;

public interface ShipmentRepo extends JpaRepository<Shipment,UUID>{


	
	List<Shipment> findByCustomer_id(UUID customerId);

	Optional<Shipment> findByTrackingNumber(@NotNull Long trackingNumber);

	 List<Shipment> findByDeliveryAgentId(@NotNull UUID deliveryAgentId);

	List<Shipment> findBySourceAndDestination(@NotNull String source, @NotNull String destination);

	List<Shipment> findByDeliveryDate(LocalDate deliveryDate);

	List<Shipment> findByStatus(@NotNull Status status);

}
