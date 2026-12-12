
package org.jsp.courierandlogistic.shipment;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

import org.hibernate.annotations.CreationTimestamp;
import org.jsp.courierandlogistic.customer.Customer;
import org.jsp.courierandlogistic.deliveryagent.DeliveryAgent;
import org.jsp.courierandlogistic.packageentity.PackageEntity;
import org.jsp.courierandlogistic.payment.Payment;
import org.jsp.courierandlogistic.transactionhistory.TrackingHistory;
import org.jsp.courierandlogistic.warehouse.WareHouse;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false)
    private UUID id;

    @Column(name = "tracking_number", nullable = false, unique = true)
    private Long trackingNumber;

    @Column(name = "source", nullable = false)
    private String source;

    @Column(name = "destination", nullable = false)
    private String destination;

    @Column(name = "weight", nullable = false)
    private Double weight;

    @CreationTimestamp
    @Column(name = "shipment_date_time")
    private LocalDateTime shipmentDateTime;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Enumerated(EnumType.STRING)
    private Status status;

    // One shipment has one package
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "package_entity", nullable = false)
    private PackageEntity packageEntity;

    // One shipment has multiple transaction histories
    @OneToMany(mappedBy = "shipment", cascade = CascadeType.ALL)
    private List<TrackingHistory> trackingHistory;

    // One shipment has one payment
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "payment", nullable = false)
    private Payment payment;

    // Multiple shipments can belong to one customer
    @ManyToOne
    @JoinColumn(name = "customer")
    private Customer customer;

    // Multiple shipments can be assigned to one delivery agent
    @ManyToOne
    @JoinColumn(name = "deliveryagent")
    private DeliveryAgent deliveryAgent;

    // Multiple shipments can belong to one warehouse
    @ManyToOne
    @JoinColumn(name = "ware_house_id")
    private WareHouse wareHouse;

    private static final AtomicLong LAST_TRACKING_NUMBER = new AtomicLong(0);

    // Automatically generate unique tracking number
    @PrePersist
    public void generateTrackingNumber() {
        if (trackingNumber == null) {
            long candidate = System.currentTimeMillis() * 1000L + ThreadLocalRandom.current().nextInt(1000);
            trackingNumber = LAST_TRACKING_NUMBER.updateAndGet(prev -> Math.max(prev + 1, candidate));
        }
    }
}
