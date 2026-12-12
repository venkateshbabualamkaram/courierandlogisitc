package org.jsp.courierandlogistic.deliveryagent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.jsp.courierandlogistic.deliveryagent.dto.DeliveryAgentRequest;
import org.jsp.courierandlogistic.deliveryagent.dto.DeliveryAgentResponse;
import org.jsp.courierandlogistic.exception.BusinessRuleViolationException;
import org.jsp.courierandlogistic.exception.IdNotFoundException;
import org.jsp.courierandlogistic.shipment.Shipment;
import org.jsp.courierandlogistic.shipment.ShipmentRepo;
import org.jsp.courierandlogistic.shipment.Status;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class DeliveryAgentService {

	private final DeliveryAgentRepository deliveryRepo;
	private final ShipmentRepo shipmentRepo;

	@Transactional
	public DeliveryAgentResponse createDeliveryService(@Valid DeliveryAgentRequest request) {
		String contact = request.contact().trim();
		if (deliveryRepo.existsByContact(contact)) {
			throw new BusinessRuleViolationException("contact is already existed: " + contact);
		}

		DeliveryAgent deliveryAgent = new DeliveryAgent();
		deliveryAgent.setName(request.name().trim());
		deliveryAgent.setContact(contact);
		deliveryAgent.setAvailability(request.availability());
		deliveryAgent.setRating(request.rating());

		DeliveryAgent saveDeliveryAgent = deliveryRepo.save(deliveryAgent);
		return mapToResponse(saveDeliveryAgent);
	}

	private DeliveryAgentResponse mapToResponse(DeliveryAgent saveDeliveryAgent) {
		
		return new DeliveryAgentResponse(
				saveDeliveryAgent.getId(),
				saveDeliveryAgent.getName(),
				saveDeliveryAgent.getContact(),
				saveDeliveryAgent.getAvailability(),
				saveDeliveryAgent.getRating()
				);
	}

	public List<DeliveryAgentResponse> getAllDeliveryAgents() {
		List<DeliveryAgent> deliveryAgents=deliveryRepo.findAll();
		return deliveryAgents.stream()
							.map(this::mapToResponse)
							.toList();
	}

	public DeliveryAgentResponse getDeliveryAgent(UUID id) {
		return mapToResponse(getEntityDeliveryAgentById(id));
	}

	private DeliveryAgent getEntityDeliveryAgentById(UUID id) {
		return deliveryRepo.findById(id).orElseThrow(() -> new IdNotFoundException("the record is not found based on this id:"+id));
	}

	public DeliveryAgentResponse getDeliveryAgentContact(String contact) {
		return mapToResponse(deliveryRepo.findByContact(contact).orElseThrow(() -> new IdNotFoundException("the record is not found based on this contact:"+contact)));
	}

	@Transactional
	public List<DeliveryAgentResponse> createAllDeliveryAgents(@Valid List<DeliveryAgentRequest> requests) {
		List<DeliveryAgent> deliveryAgents = new ArrayList<>();
		Set<String> seenContacts = new HashSet<>();

		for (DeliveryAgentRequest deliveryAgentReq : requests) {
			String contact = deliveryAgentReq.contact().trim();
			if (!seenContacts.add(contact) || deliveryRepo.existsByContact(contact)) {
				throw new BusinessRuleViolationException("contact is already existed: " + contact);
			}

			DeliveryAgent deliveryAgent = new DeliveryAgent();
			deliveryAgent.setName(deliveryAgentReq.name().trim());
			deliveryAgent.setContact(contact);
			deliveryAgent.setAvailability(deliveryAgentReq.availability());
			deliveryAgent.setRating(deliveryAgentReq.rating());

			deliveryAgents.add(deliveryAgent);
		}
		List<DeliveryAgent> savedAgents = deliveryRepo.saveAll(deliveryAgents);

		return savedAgents.stream()
							.map(this::mapToResponse)
							.toList();
	}

	public List<DeliveryAgentResponse> getByRatingGreaterThanAValue(Rating rating) {
		List<Rating> matchingRatings = Arrays.stream(Rating.values())
				.filter(r -> r.ordinal() >= rating.ordinal())
				.toList();
		List<DeliveryAgent> deliveryAgentsGreaterThanRating = deliveryRepo.findByRatingIn(matchingRatings);
		return deliveryAgentsGreaterThanRating.stream()
											.map(this::mapToResponse)
											.toList();
	}

	@Transactional
	public DeliveryAgentResponse updateDeliveryAgentDetails(DeliveryAgentRequest request, UUID id) {
		DeliveryAgent deliveryAgent = getEntityDeliveryAgentById(id);
		String contact = request.contact().trim();
		if (!deliveryAgent.getContact().equals(contact) && deliveryRepo.existsByContact(contact)) {
			throw new BusinessRuleViolationException("contact is already existed: " + contact);
		}

		deliveryAgent.setName(request.name().trim());
		deliveryAgent.setContact(contact);
		deliveryAgent.setAvailability(request.availability());
		deliveryAgent.setRating(request.rating());
		DeliveryAgent savedDeliveryAgent = deliveryRepo.save(deliveryAgent);
		return mapToResponse(savedDeliveryAgent);
	}

	@Transactional
	public DeliveryAgentResponse updateAvailabilityStatus(Boolean availabilityStatus, UUID id) {
		DeliveryAgent deliveryAgent=getEntityDeliveryAgentById(id);
		deliveryAgent.setAvailability(availabilityStatus);
		return mapToResponse(deliveryRepo.save(deliveryAgent));
	}

	public List<DeliveryAgentResponse> sortByRating(Direction direction) {
		List<DeliveryAgent> deliveryAgents=deliveryRepo.getAllRatingsBySorting();
		if(direction==Direction.DESC) {
			Collections.reverse(deliveryAgents);
		}
		return deliveryAgents.stream()
							.map(this::mapToResponse)
							.toList();
	}

	@Transactional
	public String deleteDeliveryAgent(@NotNull UUID deliveryAgentId) {
		DeliveryAgent deliveryAgent = getEntityDeliveryAgentById(deliveryAgentId);
		List<Shipment> listOfDeliveryAgentShipments = deliveryAgent.getShipments();

		boolean hasUndeliveredShipments = listOfDeliveryAgentShipments != null
				&& listOfDeliveryAgentShipments.stream().anyMatch(delivery -> delivery.getStatus() != Status.DELIVERED);

		if (hasUndeliveredShipments) {
			return "we cannot delete the delivery agent because some of the shipments are not delivered";
		}

		if (listOfDeliveryAgentShipments != null && !listOfDeliveryAgentShipments.isEmpty()) {
			listOfDeliveryAgentShipments.forEach(s -> s.setDeliveryAgent(null));
			shipmentRepo.saveAll(listOfDeliveryAgentShipments);
		}
		deliveryRepo.delete(deliveryAgent);
		return "delivery agent is sucessfully deleted";
	}

}
