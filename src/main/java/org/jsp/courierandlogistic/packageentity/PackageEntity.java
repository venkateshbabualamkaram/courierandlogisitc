package org.jsp.courierandlogistic.packageentity;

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
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
public class PackageEntity {

	@Column(name="id",updatable=false)
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;
	
	@Column(name="package_type",nullable=false)
	@Enumerated(EnumType.STRING)
	private PackageType packageType;
	
	@Column(name="frogile")
	private Boolean frogile=true;
	
	@Column(name="dimensions",nullable=false)
	private String dimensions;
	
	@OneToOne(mappedBy="packageEntity")
	private Shipment shipment;
}
