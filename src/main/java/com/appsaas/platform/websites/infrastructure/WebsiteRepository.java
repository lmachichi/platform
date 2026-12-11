package com.appsaas.platform.websites.infrastructure;

import com.appsaas.platform.websites.domain.Website;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Accès de persistance aux sites. */
public interface WebsiteRepository extends JpaRepository<Website, UUID> { }
