package org.jsp.courierandlogistic.customer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.jsp.courierandlogistic.shipment.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer,UUID>{

	boolean existsByEmailIgnoreCase(String email);

	Optional<Customer> findByEmailIgnoreCase(String email);

	Optional<Customer> findByContact(String contact);

	boolean existsByContact(String contact);

	@Query("select s from Customer c JOIN c.shipments s where s.id=?1")
	Shipment getStatusOfShipment(UUID shipmentId);

	@Query("select s from Customer c JOIN c.shipments s where s.id=?1")
	List<Shipment> getShipments(UUID shipmentId);
	
	
	

}
