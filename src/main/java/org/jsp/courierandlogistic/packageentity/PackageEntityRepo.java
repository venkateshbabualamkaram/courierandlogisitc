package org.jsp.courierandlogistic.packageentity;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PackageEntityRepo extends JpaRepository<PackageEntity,UUID>{

	List<PackageEntity> findByPackageType(PackageType packageType);

}
