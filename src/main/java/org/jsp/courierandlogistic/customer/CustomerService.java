package org.jsp.courierandlogistic.customer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.jsp.courierandlogistic.dto.CustomerRequest;
import org.jsp.courierandlogistic.dto.CustomerResponse;
import org.jsp.courierandlogistic.exception.BusinessRuleViolationException;
import org.jsp.courierandlogistic.exception.IdNotFoundException;
import org.jsp.courierandlogistic.shipment.Shipment;
import org.jsp.courierandlogistic.shipment.ShipmentRepo;
import org.jsp.courierandlogistic.shipment.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class CustomerService {

	private final CustomerRepository customerRepo;
	private final ShipmentRepo shipmentRepo;

	@Transactional
	public CustomerResponse createCustomer(@Valid CustomerRequest request) {
		String normalizedEmail = request.email().trim().toLowerCase();
		String contact = request.contact().trim();

		if (customerRepo.existsByEmailIgnoreCase(normalizedEmail)) {
			throw new BusinessRuleViolationException("email is already existed");
		}
		if (customerRepo.existsByContact(contact)) {
			throw new BusinessRuleViolationException("contact is already existed");
		}

		Customer customer = new Customer();
		customer.setName(request.name().trim());
		customer.setEmail(normalizedEmail);
		customer.setContact(contact);
		customer.setAddress(request.address().trim());
		Customer saveCustomer = customerRepo.save(customer);
		return mapToResponse(saveCustomer);
	}

	private CustomerResponse mapToResponse(Customer customer) {
		return new CustomerResponse(
				customer.getId(),
				customer.getName(),
				customer.getEmail(),
				customer.getContact(),
				customer.getAddress()
				);
	}

	public List<CustomerResponse> getAllCustomers() {
		List<Customer> customers=customerRepo.findAll();
		return customers.stream()
						.map(this::mapToResponse)
						.toList();
	}

	public CustomerResponse getCustomerById(UUID id) {
		return mapToResponse(getCustomerEntityById(id));
	}

	private Customer getCustomerEntityById(UUID id) {
		return customerRepo.findById(id).orElseThrow(() -> new IdNotFoundException("the record is not found based on this id:"+id));
	}

	public CustomerResponse getCustomerByEmail(String email) {
		return mapToResponse(customerRepo.findByEmailIgnoreCase(email).orElseThrow(() ->new IdNotFoundException("the record is not found based on this id:"+email)));
	}

	public CustomerResponse getCustomerByContactNumber(String contact) {
		return mapToResponse(customerRepo.findByContact(contact).orElseThrow(() ->new IdNotFoundException("the record is not found based on this contact number:"+contact)));
	}

	public Page<CustomerResponse> getCustomersByPaginationAndSorting(Integer pageNumber, Integer pageSize,
			String fieldName) {
		Page<Customer> pageOfCustomers=customerRepo.findAll(PageRequest.of(pageNumber, pageSize, Sort.by(fieldName)));
		return mapToResponse(pageOfCustomers);
	}
	private Page<CustomerResponse> mapToResponse(Page<Customer> pageOfCustomers) {
		return pageOfCustomers.map(this::mapToResponse);
	}
	
	@Transactional
	public List<CustomerResponse> createAllCustomers(@Valid List<CustomerRequest> customerRequests) {
		List<Customer> customers = new ArrayList<>();
		Set<String> seenEmails = new HashSet<>();
		Set<String> seenContacts = new HashSet<>();

		for (CustomerRequest customerRequest : customerRequests) {
			String normalizedEmail = customerRequest.email().trim().toLowerCase();
			String contact = customerRequest.contact().trim();

			if (!seenEmails.add(normalizedEmail) || customerRepo.existsByEmailIgnoreCase(normalizedEmail)) {
				throw new BusinessRuleViolationException("email is already existed: " + normalizedEmail);
			}
			if (!seenContacts.add(contact) || customerRepo.existsByContact(contact)) {
				throw new BusinessRuleViolationException("contact is already existed: " + contact);
			}

			Customer customer = new Customer();
			customer.setName(customerRequest.name().trim());
			customer.setEmail(normalizedEmail);
			customer.setContact(contact);
			customer.setAddress(customerRequest.address().trim());
			customers.add(customer);
		}
		return customerRepo.saveAll(customers).stream()
							.map(this::mapToResponse)
							.collect(Collectors.toList());
	}

	@Transactional
	public CustomerResponse updateCustomerById(UUID id, CustomerRequest request) {
		if (id == null) {
			throw new IllegalArgumentException("Customer id must not be null");
		}
		Customer customer = getCustomerEntityById(id);

		String normalizedEmail = request.email().trim().toLowerCase();
		String contact = request.contact().trim();

		if (!customer.getEmail().equalsIgnoreCase(normalizedEmail)
				&& customerRepo.existsByEmailIgnoreCase(normalizedEmail)) {
			throw new BusinessRuleViolationException("email is already existed");
		}
		if (!customer.getContact().equals(contact) && customerRepo.existsByContact(contact)) {
			throw new BusinessRuleViolationException("contact is already existed");
		}

		customer.setName(request.name().trim());
		customer.setEmail(normalizedEmail);
		customer.setAddress(request.address().trim());
		customer.setContact(contact);
		return mapToResponse(customerRepo.save(customer));
	}

	@Transactional
	public CustomerResponse updateCustomerById(UUID id, Map<String, Object> map) {
		if (id == null) {
			throw new IllegalArgumentException("Customer id must not be null");
		}
		Customer customer = getCustomerEntityById(id);

		map.forEach((key, value) -> {
			if (value == null) {
				return;
			}
			switch (key) {
			case "name":
				String name = value.toString().trim();
				if (name.isEmpty()) {
					throw new IllegalArgumentException("name must not be blank");
				}
				customer.setName(name);
				break;

			case "email":
				String email = value.toString().trim().toLowerCase();
				if (!customer.getEmail().equalsIgnoreCase(email) && customerRepo.existsByEmailIgnoreCase(email)) {
					throw new BusinessRuleViolationException("email is already existed");
				}
				customer.setEmail(email);
				break;

			case "address":
				String address = value.toString().trim();
				if (address.isEmpty()) {
					throw new IllegalArgumentException("address must not be blank");
				}
				customer.setAddress(address);
				break;

			case "contact":
				String contact = value.toString().trim();
				if (contact.length() != 10) {
					throw new IllegalArgumentException("contact must be 10 characters");
				}
				if (!customer.getContact().equals(contact) && customerRepo.existsByContact(contact)) {
					throw new BusinessRuleViolationException("contact is already existed");
				}
				customer.setContact(contact);
				break;

			default:
				break;
			}
		});
		return mapToResponse(customerRepo.save(customer));
	}

	@Transactional
	public String deleteCustomerById(UUID customerId) {
		Customer customer = getCustomerEntityById(customerId);

		List<Shipment> listOfShipmentsForCustomer = customer.getShipments();
		boolean hasUndeliveredShipments = listOfShipmentsForCustomer != null
				&& listOfShipmentsForCustomer.stream().anyMatch(custom -> custom.getStatus() != Status.DELIVERED);

		if (hasUndeliveredShipments) {
			return "customer is not delete because of shipments are still exist";
		}

		if (listOfShipmentsForCustomer != null && !listOfShipmentsForCustomer.isEmpty()) {
			listOfShipmentsForCustomer.forEach(s -> s.setCustomer(null));
			shipmentRepo.saveAll(listOfShipmentsForCustomer);
		}
		customerRepo.delete(customer);
		return "customer is deleted because are all delivered";
	}
	
	public Customer changeActiveState(Customer customer) {
		customer.setActive(false);
		return customer;
	}
	
}
