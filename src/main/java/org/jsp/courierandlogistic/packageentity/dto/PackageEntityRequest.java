package org.jsp.courierandlogistic.packageentity.dto;

import org.jsp.courierandlogistic.packageentity.PackageType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PackageEntityRequest(
		
		@NotNull(message="packageType is required")
		PackageType packageType,
		@NotBlank(message="dimensions must be present")
		String dimensions,
		Boolean frogile
		) {

	public PackageEntityRequest(PackageType packageType, String dimensions) {
		this(packageType, dimensions, true);
	}
}
