package org.jsp.courierandlogistic.warehouse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record WareHouseRequest(
		
		@NotBlank(message="name must be present")
		String name,
		
		@NotBlank(message="location must be present")
		String location,
		
		@NotNull
		@Positive(message="capacity must be positive")
		Double capacity,
		
		@NotBlank(message="contact must be present")
		@Size(min=10,max=10,message="contact must be 10 characters")
		String contact
		) {

}
