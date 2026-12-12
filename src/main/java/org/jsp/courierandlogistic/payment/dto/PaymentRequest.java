package org.jsp.courierandlogistic.payment.dto;

import org.jsp.courierandlogistic.payment.PaymentMethod;
import org.jsp.courierandlogistic.payment.PaymentStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PaymentRequest(
		
		@NotNull(message="amount is required")
		@Positive(message="amount must be greater than 0")
		Double amount,
		@NotNull(message="paymentMethod is required")
		PaymentMethod paymentMethod,
		@NotNull(message="paymentStatus is required")
		PaymentStatus paymentStatus
		) {

}
