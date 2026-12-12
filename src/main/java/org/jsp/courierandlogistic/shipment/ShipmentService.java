
package org.jsp.courierandlogistic.shipment;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jsp.courierandlogistic.customer.Customer;
import org.jsp.courierandlogistic.customer.CustomerRepository;
import org.jsp.courierandlogistic.deliveryagent.DeliveryAgent;
import org.jsp.courierandlogistic.deliveryagent.DeliveryAgentRepository;
import org.jsp.courierandlogistic.deliveryagent.dto.DeliveryAgentResponse;
import org.jsp.courierandlogistic.dto.CustomerResponse;
import org.jsp.courierandlogistic.exception.IdNotFoundException;
import org.jsp.courierandlogistic.packageentity.PackageEntity;
import org.jsp.courierandlogistic.packageentity.dto.PackageEntityResponse;
import org.jsp.courierandlogistic.payment.Payment;
import org.jsp.courierandlogistic.payment.dto.PaymentResponse;
import org.jsp.courierandlogistic.shipment.dto.ShipmentRequest;
import org.jsp.courierandlogistic.shipment.dto.ShipmentResponse;
import org.jsp.courierandlogistic.transactionhistory.TrackingHistory;
import org.jsp.courierandlogistic.transactionhistory.dto.TrackingHistoryRequest;
import org.jsp.courierandlogistic.transactionhistory.dto.TrackingHistoryResponse;
import org.jsp.courierandlogistic.warehouse.WareHouse;
import org.jsp.courierandlogistic.warehouse.WareHouseRepo;
import org.jsp.courierandlogistic.warehouse.dto.WareHouseResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ShipmentService {

    private final CustomerRepository customerRepo;
    private final DeliveryAgentRepository deliveryAgentRepo;
    private final WareHouseRepo wareHouseRepo;
    private final ShipmentRepo shipmentRepo;

    @Transactional
    public ShipmentResponse createShipment(@Valid ShipmentRequest request) {

        // Fetch existing entities
        Customer customer =
                getCustomerEntityById(request.customerId());

        DeliveryAgent deliveryAgent =
                getDeliveryAgentEntityById(request.deliveryAgent());

        WareHouse wareHouse =
                getWareHouseEntityById(request.wareHouse());

        // Create shipment
        Shipment shipment = new Shipment();

        shipment.setCustomer(customer);
        shipment.setDeliveryAgent(deliveryAgent);
        shipment.setWareHouse(wareHouse);

        PackageEntity incomingPackage = request.packageEntity();
        if (incomingPackage.getPackageType() == null || incomingPackage.getDimensions() == null
                || incomingPackage.getDimensions().isBlank()) {
            throw new IllegalArgumentException("packageEntity requires packageType and dimensions");
        }
        PackageEntity packageEntity = new PackageEntity();
        packageEntity.setPackageType(incomingPackage.getPackageType());
        packageEntity.setDimensions(incomingPackage.getDimensions().trim());
        packageEntity.setFrogile(incomingPackage.getFrogile() != null ? incomingPackage.getFrogile() : Boolean.TRUE);
        shipment.setPackageEntity(packageEntity);

        Payment incomingPayment = request.payment();
        if (incomingPayment.getPaymentMethod() == null || incomingPayment.getPaymentStatus() == null) {
            throw new IllegalArgumentException("payment requires paymentMethod and paymentStatus");
        }
        Payment payment = new Payment();
        payment.setPaymentMethod(incomingPayment.getPaymentMethod());
        payment.setPaymentStatus(incomingPayment.getPaymentStatus());

        Double amount = calculatePricingOnShipment(
                request.weight(), packageEntity);

        payment.setAmount(amount);
        shipment.setPayment(payment);

        shipment.setWeight(request.weight());
        shipment.setStatus(request.status());
        shipment.setDestination(request.destination().trim());
        shipment.setSource(request.source().trim());
        shipment.setDeliveryDate(request.deliveryDate());

        // Associate tracking histories with shipment
        List<TrackingHistory> histories = new ArrayList<>();

        if (request.transactionHistory() != null) {
            for (TrackingHistoryRequest history : request.transactionHistory()) {

                TrackingHistory trackingHistory = new TrackingHistory();

                trackingHistory.setLocation(history.location().trim());
                trackingHistory.setRemarks(history.remarks().trim());
                trackingHistory.setStatus(history.status());

                trackingHistory.setShipment(shipment);

                histories.add(trackingHistory);
            }
        }

        shipment.setTrackingHistory(histories);
        // Save shipment
        Shipment saved = shipmentRepo.save(shipment);

        // Convert saved entity into response DTO
        return mapToResponse(saved);
    }

    // Convert Shipment entity into ShipmentResponse
    private ShipmentResponse mapToResponse(Shipment saved) {

        CustomerResponse customerResponse = saved.getCustomer() != null
                ? mapToRespnseCustomer(saved.getCustomer())
                : null;

        DeliveryAgentResponse deliveryAgentResponse = saved.getDeliveryAgent() != null
                ? mapToResponseDelivery(saved.getDeliveryAgent())
                : null;

        WareHouseResponse wareHouseResponse = saved.getWareHouse() != null
                ? mapToResponseWareHouse(saved.getWareHouse())
                : null;

        PackageEntityResponse packageResponse = saved.getPackageEntity() != null
                ? mapToResponsePackage(saved.getPackageEntity())
                : null;

        PaymentResponse paymentResponse = saved.getPayment() != null
                ? mapToResponsePayment(saved.getPayment())
                : null;

        List<TrackingHistoryResponse> trackingHistoryResponses = saved.getTrackingHistory() != null
                ? saved.getTrackingHistory().stream().map(this::mapToResponse).toList()
                : List.of();

        return new ShipmentResponse(
                saved.getId(),
                saved.getTrackingNumber(),
                saved.getSource(),
                saved.getDestination(),
                saved.getWeight(),
                saved.getDeliveryDate(),
                saved.getStatus(),
                customerResponse,
                deliveryAgentResponse,
                wareHouseResponse,
                paymentResponse,
                packageResponse,
                trackingHistoryResponses
        );
    }

    // TrackingHistory entity to TrackingHistoryResponse
    private TrackingHistoryResponse mapToResponse(TrackingHistory history) {

        return new TrackingHistoryResponse(
                history.getId(),
                history.getLocation(),
                history.getRemarks(),
                history.getStatus()
        );
    }

    // Payment entity to PaymentResponse
    private PaymentResponse mapToResponsePayment(Payment payment) {

        return new PaymentResponse(
                payment.getId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getPaymentDateTime()
        );
    }

    // PackageEntity to PackageEntityResponse
    private PackageEntityResponse mapToResponsePackage(
            PackageEntity packageEntity) {

        return new PackageEntityResponse(
                packageEntity.getId(),
                packageEntity.getPackageType(),
                packageEntity.getFrogile(),
                packageEntity.getDimensions()
        );
    }

    // WareHouse entity to WareHouseResponse
    private WareHouseResponse mapToResponseWareHouse(WareHouse saved) {

        return new WareHouseResponse(
                saved.getId(),
                saved.getName(),
                saved.getLocation(),
                saved.getCapacity(),
                saved.getContact()
        );
    }

    // DeliveryAgent entity to DeliveryAgentResponse
    private DeliveryAgentResponse mapToResponseDelivery(
            DeliveryAgent saveDeliveryAgent) {

        return new DeliveryAgentResponse(
                saveDeliveryAgent.getId(),
                saveDeliveryAgent.getName(),
                saveDeliveryAgent.getContact(),
                saveDeliveryAgent.getAvailability(),
                saveDeliveryAgent.getRating()
        );
    }

    // Customer entity to CustomerResponse
    private CustomerResponse mapToRespnseCustomer(Customer customer) {

        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getContact(),
                customer.getAddress()
        );
    }

    // Find Warehouse
    private WareHouse getWareHouseEntityById(
            @NotNull UUID wareHouse) {

        return wareHouseRepo.findById(wareHouse)
                .orElseThrow(() ->
                        new IdNotFoundException(
                                "Warehouse record not found"));
    }

    // Find DeliveryAgent
    private DeliveryAgent getDeliveryAgentEntityById(
            @NotNull UUID deliveryAgent) {

        return deliveryAgentRepo.findById(deliveryAgent)
                .orElseThrow(() ->
                        new IdNotFoundException(
                                "Delivery agent record not found"));
    }

    // Find Customer
    private Customer getCustomerEntityById(
            @NotNull UUID customerId) {

        return customerRepo.findById(customerId)
                .orElseThrow(() ->
                        new IdNotFoundException(
                                "Customer record not found"));
    }

    private Double calculatePricingOnShipment(
            Double weight, PackageEntity packageEntity) {

        Double weightPerKg = 50.00;
        Double frogileCharge = 100.00;

        Double amount = weight * weightPerKg;

        if (Boolean.TRUE.equals(packageEntity.getFrogile())) {
            amount += frogileCharge;
        }

        return amount;
    }

    @Transactional(readOnly = true)
    public List<ShipmentResponse> getAllShipments() {

        return shipmentRepo.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getShipmentById(UUID id) {

        return mapToResponse(getShipmentEntityById(id));
    }

    private Shipment getShipmentEntityById(UUID id) {

        return shipmentRepo.findById(id)
                .orElseThrow(() ->
                        new IdNotFoundException(
                                "the record is not found based on this id"));
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getShipmentByTrackingNumber(
            @NotNull Long trackingNumber) {

        return mapToResponse(
                shipmentRepo.findByTrackingNumber(trackingNumber)
                        .orElseThrow(() ->
                                new IdNotFoundException(
                                        "the record is not found based on this trackingNumber"))
        );
    }

    @Transactional(readOnly = true)
    public List<ShipmentResponse> getShipmentsByCustomerId(
            @NotNull UUID customerId) {

        return shipmentRepo.findByCustomer_id(customerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ShipmentResponse> getShipmentsByDeliveryAgentId(
            @NotNull UUID deliveryAgentId) {

        return shipmentRepo.findByDeliveryAgentId(deliveryAgentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ShipmentResponse> getShipmentBySourceAndDestination(
            @NotNull String source,
            @NotNull String destination) {

        return shipmentRepo.findBySourceAndDestination(source, destination)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ShipmentResponse> getByDeliveryDate(
            LocalDate deliveryDate) {

        return shipmentRepo.findByDeliveryDate(deliveryDate)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<ShipmentResponse> getDataPaginationAndSorting(
            Integer pageNumber,
            Integer pageSize,
            String fieldName) {

        Page<Shipment> page = shipmentRepo.findAll(
                PageRequest.of(
                        pageNumber,
                        pageSize,
                        Sort.by(fieldName)
                )
        );

        return page.map(shipment -> mapToResponse(shipment));
    }

    @Transactional
    public String updateStatusWithId(Status status, UUID id) {

        Shipment shipment = getShipmentEntityById(id);
        shipment.setStatus(status);

        shipmentRepo.save(shipment);

        return "it is successfully updated in the database";
    }

    @Transactional
    public String assignDeliveryStatus(
            @NotNull UUID shipmentId,
            @NotNull UUID agentId) {

        DeliveryAgent agent = getDeliveryAgentEntityById(agentId);

        Shipment shipment = getShipmentEntityById(shipmentId);

        shipment.setDeliveryAgent(agent);
        shipmentRepo.save(shipment);

        return "delivery agent is added to the particular shipment";
    }

    @Transactional
    public String assignWareHouse(
            @NotNull UUID shipmentId,
            @NotNull UUID wareHouseId) {

        WareHouse wareHouse = getWareHouseEntityById(wareHouseId);

        Shipment shipment = getShipmentEntityById(shipmentId);

        shipment.setWareHouse(wareHouse);
        shipmentRepo.save(shipment);

        return "warehouse assigned to the shipment";
    }

    @Transactional
    public String deleteShipment(UUID shipmentId) {
        Shipment shipment = getShipmentEntityById(shipmentId);
        shipmentRepo.delete(shipment);
        return "shipment deleted successfully";
    }

    @Transactional(readOnly=true)
	public List<ShipmentResponse> getShipmentWithStatus(@NotNull Status status) {
		List<Shipment> listOfShipmentsBasedOnStatus=shipmentRepo.findByStatus(status);
		return listOfShipmentsBasedOnStatus.stream()
											.map(this::mapToResponse)
											.toList();
	}
}
