package org.jsp.courierandlogistic.packageentity;

import java.util.List;

import org.jsp.courierandlogistic.packageentity.dto.PackageEntityRequest;
import org.jsp.courierandlogistic.packageentity.dto.PackageEntityResponse;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class PackageEntityService {
	
	private final PackageEntityRepo packageEntityRepo;

	@Transactional
	public PackageEntityResponse createPackageEntity(@Valid PackageEntityRequest request) {
		PackageEntity packageEntity=new PackageEntity();
		packageEntity.setPackageType(request.packageType());
		packageEntity.setDimensions(request.dimensions().trim());
		if (request.frogile() != null) {
			packageEntity.setFrogile(request.frogile());
		}
		PackageEntity entity=packageEntityRepo.save(packageEntity);
		return mapToResponse(entity);
	}

	private PackageEntityResponse mapToResponse(PackageEntity packageEntity) {
		return new PackageEntityResponse(
				packageEntity.getId(),
				packageEntity.getPackageType(),
				packageEntity.getFrogile(),
				packageEntity.getDimensions()
				);
	}

	public List<PackageEntityResponse> getAllPackageEntites() {
		return packageEntityRepo.findAll()
						.stream()
						.map(this::mapToResponse)
						.toList();
	}

	public List<PackageEntityResponse> getByPackageType(PackageType packageType) {
		
		return packageEntityRepo.findByPackageType(packageType)
								.stream()
								.map(this::mapToResponse)
								.toList();
	}
	
}
