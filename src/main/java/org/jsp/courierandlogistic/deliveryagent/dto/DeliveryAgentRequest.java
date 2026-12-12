package org.jsp.courierandlogistic.deliveryagent.dto;



import org.jsp.courierandlogistic.deliveryagent.Rating;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DeliveryAgentRequest(
		
		@NotBlank(message="name must be required")
		String name,
		
		@NotBlank(message="phone number is required")
		@Size(min=10,max=10,message="phone number must be 10 characters")
		String contact,
		
		@NotNull
		Boolean availability,
	
		@NotNull
		Rating rating
		) {

}
