package org.jsp.courierandlogistic.payment;

import java.util.List;
import java.util.UUID;

import org.jsp.courierandlogistic.payment.dto.PaymentRequest;
import org.jsp.courierandlogistic.payment.dto.PaymentResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/v1/payment")
@AllArgsConstructor
public class PaymentController {
	
	private final PaymentService paymentService;

	@PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
	@RequestMapping(method=RequestMethod.POST)
	@ResponseStatus(HttpStatus.CREATED)
	public PaymentResponse createPayment(@Valid @RequestBody PaymentRequest request) {
		return paymentService.createPayment(request);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
	@GetMapping("/id")
	@ResponseStatus(HttpStatus.OK)
	public PaymentResponse getById(@RequestParam("id") UUID id) {
		return paymentService.getById(id);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	public List<PaymentResponse> getAllPayments(){
		return paymentService.getAllPayments();
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
	@GetMapping("/id/{customerId}")
	@ResponseStatus(HttpStatus.OK)
	public List<PaymentResponse> getAllPaymentsDoneByCustomerId(@PathVariable UUID customerId){
		return paymentService.getAllPaymentsDoneByCustomerId(customerId);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/paymentMethod")
	@ResponseStatus(HttpStatus.OK)
	public List<PaymentResponse> getPaymentsWithPaymentMethod(@RequestParam("paymentMethod") PaymentMethod paymentMethod){
		return paymentService.getPaymentsWithPaymentMethod(paymentMethod);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'DELIVERY_AGENT')")
	@RequestMapping(value="/paymentStatus", method={RequestMethod.PATCH, RequestMethod.GET})
	public String updatePaymentStatus(@RequestParam("paymentStatus") PaymentStatus paymentStatus,@RequestParam("id") UUID id) {
		return paymentService.updatePaymentStatus(paymentStatus,id);
	}
}
