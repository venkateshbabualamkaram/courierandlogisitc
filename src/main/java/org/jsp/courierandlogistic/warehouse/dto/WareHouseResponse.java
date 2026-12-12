package org.jsp.courierandlogistic.warehouse.dto;

import java.util.UUID;

public record WareHouseResponse(
		
		UUID id,
		String name,
		String location,
		Double capacity,
		String contact
		) {

}
