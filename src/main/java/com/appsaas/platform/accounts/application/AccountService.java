package com.appsaas.platform.accounts.application;

import com.appsaas.platform.accounts.api.AccountRequest;
import com.appsaas.platform.accounts.api.AccountPasswordResponse;
import com.appsaas.platform.accounts.api.AccountResponse;
import com.appsaas.platform.accounts.domain.Account;
import com.appsaas.platform.accounts.infrastructure.AccountRepository;
import com.appsaas.platform.websites.domain.Website;
import com.appsaas.platform.websites.infrastructure.WebsiteRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Logique applicative des comptes globaux liés à un site. */
@Service
@Transactional
public class AccountService {
    private final AccountRepository accountRepository;
    private final WebsiteRepository websiteRepository;
    private final AccountPasswordCipher passwordCipher;

    /** Injecte les accès de persistance requis. */
    public AccountService(AccountRepository accountRepository, WebsiteRepository websiteRepository,
                          AccountPasswordCipher passwordCipher) {
        this.accountRepository = accountRepository;
        this.websiteRepository = websiteRepository;
        this.passwordCipher = passwordCipher;
    }

    /** Liste les comptes sans inclure aucun secret. */
    @Transactional(readOnly = true)
    public List<AccountResponse> getAll() {
        return accountRepository.findAll().stream().map(AccountResponse::new).toList();
    }

    /** Recherche un compte par UUID sans inclure aucun secret. */
    @Transactional(readOnly = true)
    public AccountResponse getById(UUID id) { return new AccountResponse(findAccount(id)); }

    /** Déchiffre le secret uniquement à la demande explicite du SUPER_ADMIN. */
    @Transactional(readOnly = true)
    public AccountPasswordResponse getPassword(UUID id) {
        Account account = findAccount(id);
        if (!account.isPasswordAvailable()) {
            throw new AccountPasswordUnavailableException(
                    "Le mot de passe de ce compte historique doit être redéfini avant consultation.");
        }
        return new AccountPasswordResponse(passwordCipher.decrypt(account.getPasswordCiphertext()));
    }

    /** Crée un compte rattaché à un site existant. */
    public AccountResponse create(AccountRequest request) {
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire à la création.");
        }
        if (request.getPassword().length() < 8 || request.getPassword().length() > 72) {
            throw new IllegalArgumentException("Le mot de passe doit comporter de 8 à 72 caractères.");
        }
        Website website = findWebsite(request.getWebsiteId());
        Account account = new Account(request.getName().trim(), request.getIdentifier().trim(),
                passwordCipher.encrypt(request.getPassword()), website);
        return new AccountResponse(accountRepository.save(account));
    }

    /** Remplace les données du compte; un mot de passe absent ou blanc conserve la valeur chiffrée. */
    public AccountResponse update(UUID id, AccountRequest request) {
        Account account = findAccount(id);
        account.update(request.getName().trim(), request.getIdentifier().trim(), findWebsite(request.getWebsiteId()));
        if (!account.isPasswordAvailable() && (request.getPassword() == null || request.getPassword().isBlank())) {
            throw new IllegalArgumentException("Définissez un nouveau mot de passe pour régulariser ce compte historique.");
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            if (request.getPassword().length() < 8 || request.getPassword().length() > 72) {
                throw new IllegalArgumentException("Le mot de passe doit comporter de 8 à 72 caractères.");
            }
            account.changePasswordCiphertext(passwordCipher.encrypt(request.getPassword()));
        }
        return new AccountResponse(accountRepository.save(account));
    }

    /** Supprime définitivement un compte. */
    public void delete(UUID id) { accountRepository.delete(findAccount(id)); }

    /** Recherche le compte et signale son absence. */
    private Account findAccount(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Compte introuvable : " + id));
    }

    /** Recherche le site d’association et signale son absence. */
    private Website findWebsite(UUID id) {
        return websiteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Site introuvable : " + id));
    }

}
