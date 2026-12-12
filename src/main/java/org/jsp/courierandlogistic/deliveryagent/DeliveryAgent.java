
package org.jsp.courierandlogistic.deliveryagent;

import java.util.List;
import java.util.UUID;

import org.jsp.courierandlogistic.shipment.Shipment;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DeliveryAgent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "contact", nullable = false, unique = true, length = 10)
    private String contact;

    @Column(name = "availability", nullable = false)
    private Boolean availability = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "rating")
    private Rating rating;

    // One delivery agent can handle multiple shipments
    @OneToMany(mappedBy = "deliveryAgent")
    private List<Shipment> shipments;
}
