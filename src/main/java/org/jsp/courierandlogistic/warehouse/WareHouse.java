

package org.jsp.courierandlogistic.warehouse;

import java.util.List;
import java.util.UUID;

import org.jsp.courierandlogistic.shipment.Shipment;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class WareHouse {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "location", nullable = false)
    private String location;

    @Column(name = "capacity", nullable = false)
    private Double capacity;

    @Column(name = "contact", nullable = false, unique = true, length = 10)
    private String contact;

    // One warehouse can handle multiple shipments
    @OneToMany(mappedBy = "wareHouse")
    private List<Shipment> shipments;
}
