package org.jsp.courierandlogistic.packageentity.dto;

import java.util.UUID;

import org.jsp.courierandlogistic.packageentity.PackageType;

public record PackageEntityResponse(
		
		UUID id,
		PackageType packageType,
		Boolean frogile,
		String dimensions
		) {

}
