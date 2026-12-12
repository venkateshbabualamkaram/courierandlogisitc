package org.jsp.courierandlogistic.transactionhistory.dto;

import java.util.UUID;


import org.jsp.courierandlogistic.shipment.Status;

public record TrackingHistoryResponse(
		
		UUID id,
		
		String location,
		
		String remarks,
		
		Status status
		
		) {

}
