package org.jsp.courierandlogistic.payment.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import org.jsp.courierandlogistic.payment.PaymentMethod;
import org.jsp.courierandlogistic.payment.PaymentStatus;

public record PaymentResponse(
		UUID id,
		Double amount,
		PaymentMethod paymentMethod,
		PaymentStatus paymentStatus,
		LocalDateTime paymentDateTime
		) {

}
