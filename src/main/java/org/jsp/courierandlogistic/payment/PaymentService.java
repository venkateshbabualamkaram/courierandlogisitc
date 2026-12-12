package org.jsp.courierandlogistic.payment;

import java.util.List;
import java.util.UUID;

import org.jsp.courierandlogistic.exception.IdNotFoundException;
import org.jsp.courierandlogistic.payment.dto.PaymentRequest;
import org.jsp.courierandlogistic.payment.dto.PaymentResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;


@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class PaymentService {
	
	private final PaymentRepo paymentRepo;

	@Transactional
	public PaymentResponse createPayment(@Valid PaymentRequest request) {
		
		Payment payment=new Payment();
		payment.setAmount(request.amount());
		payment.setPaymentMethod(request.paymentMethod());
		payment.setPaymentStatus(request.paymentStatus());
		

		return mapToResponse(paymentRepo.save(payment));
	}

	private PaymentResponse mapToResponse(Payment payment) {
		
		return new PaymentResponse(
					payment.getId(),
					payment.getAmount(),
					payment.getPaymentMethod(),
					payment.getPaymentStatus(),
					payment.getPaymentDateTime()
				);
	}

	public PaymentResponse getById(UUID id) {
		return mapToResponse(getPaymentEntityById(id));
	}

	private Payment getPaymentEntityById(UUID id) {
		return paymentRepo.findById(id).orElseThrow(() -> new IdNotFoundException("the record is not found based on this id"));
	}

	public List<PaymentResponse> getAllPayments() {
		return paymentRepo.findAll()
						.stream()
						.map(this::mapToResponse)
						.toList();
	}

	public List<PaymentResponse> getAllPaymentsDoneByCustomerId(UUID customerId) {
		List<Payment> payments=paymentRepo.findByShipmentCustomerId(customerId);
		return payments.stream()
						.map(this::mapToResponse)
						.toList();
	}

	public List<PaymentResponse> getPaymentsWithPaymentMethod(PaymentMethod paymentMethod) {
		return paymentRepo.findByPaymentMethod(paymentMethod)
						.stream()
						.map(this::mapToResponse)
						.toList();
	}

	@Transactional
	public String updatePaymentStatus(PaymentStatus paymentStatus,UUID id) {
		
		Payment payment=getPaymentEntityById(id);
		payment.setPaymentStatus(paymentStatus);
		paymentRepo.save(payment);
		return "paymentstatus is successfully changed";
	}
	

}
