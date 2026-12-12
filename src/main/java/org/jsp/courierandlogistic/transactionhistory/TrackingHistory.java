
package org.jsp.courierandlogistic.transactionhistory;

import java.util.UUID;

import org.jsp.courierandlogistic.shipment.Shipment;
import org.jsp.courierandlogistic.shipment.Status;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class TrackingHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false)
    private UUID id;

    @Column(name = "location", nullable = false)
    private String location;

    @Column(name = "remarks")
    private String remarks;	

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private Status status;

    // Multiple transaction histories belong to one shipment
    @ManyToOne
    @JoinColumn(name = "shipment_id", nullable = false)
    private Shipment shipment;
}
