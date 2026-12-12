package org.jsp.courierandlogistic.user;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User,UUID>{

	Optional<User> findByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCase(String normalizedEmail);

	boolean existsByPhoneNumber(String phoneNumber);

	boolean existsByUserRole(UserRole userRole);
}
