package org.jsp.courierandlogistic.warehouse;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WareHouseRepo extends JpaRepository<WareHouse,UUID>{

	Optional<WareHouse> findByLocationIgnoreCase(String location);

	Optional<WareHouse> findByContact(String contactNumber);

	boolean existsByContact(String contact);

}
