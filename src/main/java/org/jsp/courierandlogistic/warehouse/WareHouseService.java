package org.jsp.courierandlogistic.warehouse;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.jsp.courierandlogistic.exception.BusinessRuleViolationException;
import org.jsp.courierandlogistic.exception.IdNotFoundException;
import org.jsp.courierandlogistic.shipment.Shipment;
import org.jsp.courierandlogistic.shipment.ShipmentRepo;
import org.jsp.courierandlogistic.shipment.Status;
import org.jsp.courierandlogistic.warehouse.dto.WareHouseRequest;
import org.jsp.courierandlogistic.warehouse.dto.WareHouseResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
@Transactional(readOnly=true)
public class WareHouseService {
	
	private final WareHouseRepo wareHouseRepo;
	private final ShipmentRepo shipmentRepo;

	@Transactional
	public WareHouseResponse createWareHouse(@Valid WareHouseRequest request) {
		String contact = request.contact().trim();
		if (wareHouseRepo.existsByContact(contact)) {
			throw new BusinessRuleViolationException("contact is already existed: " + contact);
		}

		WareHouse wareHouse = new WareHouse();
		wareHouse.setCapacity(request.capacity());
		wareHouse.setContact(contact);
		wareHouse.setLocation(request.location().trim());
		wareHouse.setName(request.name().trim());
		WareHouse saved = wareHouseRepo.save(wareHouse);
		return mapToResponse(saved);
	}

	private WareHouseResponse mapToResponse(WareHouse saved) {
		return new WareHouseResponse(
				saved.getId(),
				saved.getName(),
				saved.getLocation(),
				saved.getCapacity(),
				saved.getContact()
				);
	}

	public List<WareHouseResponse> getAllWareHouse() {
		List<WareHouse> wareHouses=wareHouseRepo.findAll();
		return wareHouses.stream()
						.map(this::mapToResponse)
						.toList();
	}

	@Transactional
	public List<WareHouseResponse> createAllWareHouse(@Valid List<WareHouseRequest> requests) {
		List<WareHouse> wareHouses = new ArrayList<>();
		Set<String> seenContacts = new HashSet<>();

		for (WareHouseRequest request : requests) {
			String contact = request.contact().trim();
			if (!seenContacts.add(contact) || wareHouseRepo.existsByContact(contact)) {
				throw new BusinessRuleViolationException("contact is already existed: " + contact);
			}
			WareHouse wareHouse = new WareHouse();
			wareHouse.setName(request.name().trim());
			wareHouse.setContact(contact);
			wareHouse.setLocation(request.location().trim());
			wareHouse.setCapacity(request.capacity());
			wareHouses.add(wareHouse);
		}
		List<WareHouse> warehouses = wareHouseRepo.saveAll(wareHouses);
		return warehouses.stream()
							.map(this::mapToResponse)
							.toList();
	}
	
	public WareHouseResponse getWareHouseById(UUID id) {
		return mapToResponse(getWareHouseEntityById(id));
	}

	public WareHouse getWareHouseEntityById(UUID id) {
		return wareHouseRepo.findById(id).orElseThrow(() -> new IdNotFoundException("the record is not found based on this id"));
	}

	public WareHouseResponse getWareHouseByLocation(String location) {
		WareHouse wareHouse = wareHouseRepo.findByLocationIgnoreCase(location.trim())
				.orElseThrow(() -> new IdNotFoundException("the record is not found based on this location: " + location));
		return mapToResponse(wareHouse);
	}

	public WareHouseResponse getWareHouseByContactNumber(String contactNumber) {
		WareHouse wareHouse = wareHouseRepo.findByContact(contactNumber.trim())
				.orElseThrow(() -> new IdNotFoundException("the record is not found based on this contact: " + contactNumber));
		return mapToResponse(wareHouse);
	}

	@Transactional
	public WareHouseResponse updateWareHouse(WareHouseRequest request, @NotNull UUID id) {
		WareHouse wareHouse = getWareHouseEntityById(id);
		String contact = request.contact().trim();
		if (!wareHouse.getContact().equals(contact) && wareHouseRepo.existsByContact(contact)) {
			throw new BusinessRuleViolationException("contact is already existed: " + contact);
		}

		wareHouse.setName(request.name().trim());
		wareHouse.setLocation(request.location().trim());
		wareHouse.setContact(contact);
		wareHouse.setCapacity(request.capacity());

		WareHouse saved = wareHouseRepo.save(wareHouse);
		return mapToResponse(saved);
	}

	@Transactional
	public WareHouseResponse updateWareHouseByFields(@NotNull UUID id, Map<String, Object> map) {
		WareHouse wareHouse = getWareHouseEntityById(id);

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
				wareHouse.setName(name);
				break;
			case "location":
				String location = value.toString().trim();
				if (location.isEmpty()) {
					throw new IllegalArgumentException("location must not be blank");
				}
				wareHouse.setLocation(location);
				break;
			case "capacity":
				if (!(value instanceof Number num) || num.doubleValue() <= 0) {
					throw new IllegalArgumentException("capacity must be a positive number");
				}
				wareHouse.setCapacity(num.doubleValue());
				break;
			case "contact":
				String contact = value.toString().trim();
				if (contact.length() != 10) {
					throw new IllegalArgumentException("contact must be 10 characters");
				}
				if (!wareHouse.getContact().equals(contact) && wareHouseRepo.existsByContact(contact)) {
					throw new BusinessRuleViolationException("contact is already existed: " + contact);
				}
				wareHouse.setContact(contact);
				break;
			default:
				break;
			}
		});
		WareHouse updated = wareHouseRepo.save(wareHouse);
		return mapToResponse(updated);
	}

	@Transactional
	public String deleteWareHouse(@NotNull UUID id) {
		WareHouse wareHouse = getWareHouseEntityById(id);
		List<Shipment> wareHouseShipments = wareHouse.getShipments();

		boolean hasUndeliveredShipments = wareHouseShipments != null
				&& wareHouseShipments.stream().anyMatch(shipment -> shipment.getStatus() != Status.DELIVERED);

		if (hasUndeliveredShipments) {
			return "we can not delete the wareHouse because some shipments are not delivered";
		}

		if (wareHouseShipments != null && !wareHouseShipments.isEmpty()) {
			wareHouseShipments.forEach(s -> s.setWareHouse(null));
			shipmentRepo.saveAll(wareHouseShipments);
		}
		wareHouseRepo.delete(wareHouse);
		return "your warehouse is delivered all the shipments so it is successfully deleted";
	}
}
