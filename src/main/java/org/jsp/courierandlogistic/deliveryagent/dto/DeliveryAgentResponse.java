package org.jsp.courierandlogistic.deliveryagent.dto;

import java.util.UUID;

import org.jsp.courierandlogistic.deliveryagent.Rating;

public record DeliveryAgentResponse(
		
		UUID id,
		
		String name,
		
		String contact,
		
		Boolean availability,
		
		Rating rating
		
		) {

}
