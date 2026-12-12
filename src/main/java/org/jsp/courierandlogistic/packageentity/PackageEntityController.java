package org.jsp.courierandlogistic.packageentity;

import java.util.List;

import org.jsp.courierandlogistic.packageentity.dto.PackageEntityRequest;
import org.jsp.courierandlogistic.packageentity.dto.PackageEntityResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/v1/packageentity")
@AllArgsConstructor
public class PackageEntityController {
	
	private final PackageEntityService packageEntityService;

	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'CUSTOMER')")
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PackageEntityResponse createPackageEntity(@Valid @RequestBody PackageEntityRequest request) {
		return packageEntityService.createPackageEntity(request);
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'DELIVERY_AGENT', 'CUSTOMER')")
	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	public List<PackageEntityResponse> getAllPackageEntity(){
		return packageEntityService.getAllPackageEntites();
	}
	
	@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_MANAGER', 'DELIVERY_AGENT', 'CUSTOMER')")
	@GetMapping("/packageType")
	public List<PackageEntityResponse> getByPackageType(@RequestParam("packageType") PackageType packageType) {
		return packageEntityService.getByPackageType(packageType);
	}
}
