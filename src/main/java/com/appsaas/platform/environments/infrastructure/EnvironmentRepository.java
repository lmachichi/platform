package com.appsaas.platform.environments.infrastructure;

import com.appsaas.platform.environments.domain.Environment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnvironmentRepository extends JpaRepository<Environment, UUID> {
    List<Environment> findByDeletedAtIsNullOrderByLastModifiedAtDesc();
    List<Environment> findAllByOrderByCreatedAtDesc();
    Optional<Environment> findByIdAndDeletedAtIsNull(UUID id);
}
