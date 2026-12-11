package com.appsaas.platform.accounts.infrastructure;

import com.appsaas.platform.accounts.domain.Account;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Accès de persistance et recherche d’usage des sites par les comptes. */
public interface AccountRepository extends JpaRepository<Account, UUID> {

    /** Indique si un site est encore référencé par un compte. */
    boolean existsByWebsite_Id(UUID websiteId);
}
