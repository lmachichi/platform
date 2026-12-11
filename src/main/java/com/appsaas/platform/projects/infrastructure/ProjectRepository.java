package com.appsaas.platform.projects.infrastructure;

import com.appsaas.platform.projects.domain.Project;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repository Spring Data des projets globaux de la plateforme. */
public interface ProjectRepository extends JpaRepository<Project, UUID> {
}
