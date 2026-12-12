package org.jsp.courierandlogistic.shipment.dto;

import java.time.LocalDate;



import java.util.List;
import java.util.UUID;

import org.jsp.courierandlogistic.customer.Customer;
import org.jsp.courierandlogistic.deliveryagent.DeliveryAgent;
import org.jsp.courierandlogistic.deliveryagent.dto.DeliveryAgentResponse;
import org.jsp.courierandlogistic.dto.CustomerResponse;
import org.jsp.courierandlogistic.packageentity.PackageEntity;
import org.jsp.courierandlogistic.packageentity.dto.PackageEntityResponse;
import org.jsp.courierandlogistic.payment.Payment;
import org.jsp.courierandlogistic.payment.dto.PaymentResponse;
import org.jsp.courierandlogistic.shipment.Status;
import org.jsp.courierandlogistic.transactionhistory.TrackingHistory;
import org.jsp.courierandlogistic.transactionhistory.dto.TrackingHistoryResponse;
import org.jsp.courierandlogistic.warehouse.WareHouse;
import org.jsp.courierandlogistic.warehouse.dto.WareHouseResponse;

public record ShipmentResponse(
		UUID id,
		Long trackingNumber,
		String source,
		String destination,
		Double weight,
		LocalDate deliveryDate,
		Status status,
		CustomerResponse customer,
		DeliveryAgentResponse deliveryAgent,
		WareHouseResponse wareHouse,
		PaymentResponse payment,
		PackageEntityResponse packageEntity,
		List<TrackingHistoryResponse> transactionHistory
		) {

}
