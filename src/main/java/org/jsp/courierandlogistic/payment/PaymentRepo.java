package org.jsp.courierandlogistic.payment;

import java.util.List;
import java.util.UUID;

import org.jsp.courierandlogistic.payment.dto.PaymentResponse;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepo extends JpaRepository<Payment,UUID>{

	List<Payment> findByShipmentCustomerId(UUID customerId);

	List<Payment> findByPaymentMethod(PaymentMethod paymentMethod);

	List<Payment> findByPaymentStatus(PaymentStatus paymentStatus);

}
