package org.jsp.courierandlogistic.deliveryagent;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface DeliveryAgentRepository extends JpaRepository<DeliveryAgent,UUID>{

	Optional<DeliveryAgent> findByContact(String contact);

	boolean existsByContact(String contact);

	List<DeliveryAgent> findByRatingIn(Collection<Rating> ratings);

	@Query("""
		    SELECT d FROM DeliveryAgent d
		    ORDER BY
		    CASE d.rating
		        WHEN org.jsp.courierandlogistic.deliveryagent.Rating.ONE_STAR THEN 1
		        WHEN org.jsp.courierandlogistic.deliveryagent.Rating.TWO_STAR THEN 2
		        WHEN org.jsp.courierandlogistic.deliveryagent.Rating.THREE_STAR THEN 3
		        WHEN org.jsp.courierandlogistic.deliveryagent.Rating.FOUR_STAR THEN 4
		        WHEN org.jsp.courierandlogistic.deliveryagent.Rating.FIVE_STAR THEN 5
		        ELSE 0
		    END
		    """)
	List<DeliveryAgent> getAllRatingsBySorting();
}
