package com.appsaas.platform.websites.application;

import com.appsaas.platform.accounts.infrastructure.AccountRepository;
import com.appsaas.platform.websites.api.WebsiteRequest;
import com.appsaas.platform.websites.api.WebsiteResponse;
import com.appsaas.platform.websites.domain.Website;
import com.appsaas.platform.websites.infrastructure.WebsiteRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Logique applicative des sites globaux. */
@Service
@Transactional
public class WebsiteService {
    private final WebsiteRepository websiteRepository;
    private final AccountRepository accountRepository;

    /** Injecte les accès de persistance requis. */
    public WebsiteService(WebsiteRepository websiteRepository, AccountRepository accountRepository) {
        this.websiteRepository = websiteRepository;
        this.accountRepository = accountRepository;
    }

    /** Liste les sites. */
    @Transactional(readOnly = true)
    public List<WebsiteResponse> getAll() {
        return websiteRepository.findAll().stream().map(WebsiteResponse::new).toList();
    }

    /** Recherche un site par UUID. */
    @Transactional(readOnly = true)
    public WebsiteResponse getById(UUID id) { return new WebsiteResponse(findWebsite(id)); }

    /** Crée un site après nettoyage des espaces périphériques. */
    public WebsiteResponse create(WebsiteRequest request) {
        return new WebsiteResponse(websiteRepository.save(new Website(request.getName().trim())));
    }

    /** Remplace le nom d’un site. */
    public WebsiteResponse update(UUID id, WebsiteRequest request) {
        Website website = findWebsite(id);
        website.rename(request.getName().trim());
        return new WebsiteResponse(websiteRepository.save(website));
    }

    /** Supprime le site uniquement s’il n’est référencé par aucun compte. */
    public void delete(UUID id) {
        Website website = findWebsite(id);
        if (accountRepository.existsByWebsite_Id(id)) {
            throw new DataIntegrityViolationException("Le site possède encore des comptes associés.");
        }
        websiteRepository.delete(website);
    }

    /** Recherche le site et signale son absence. */
    private Website findWebsite(UUID id) {
        return websiteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Site introuvable : " + id));
    }
}
