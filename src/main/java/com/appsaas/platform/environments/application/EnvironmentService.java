package com.appsaas.platform.environments.application;

import com.appsaas.platform.accounts.application.AccountPasswordCipher;
import com.appsaas.platform.environments.api.EnvironmentRequest;
import com.appsaas.platform.environments.api.EnvironmentResponse;
import com.appsaas.platform.environments.domain.Environment;
import com.appsaas.platform.environments.infrastructure.EnvironmentRepository;
import jakarta.persistence.EntityNotFoundException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** CRUD des environnements avec chiffrement AES-GCM de toute la charge utile sensible. */
@Service
@Transactional
public class EnvironmentService {
    private static final List<String> SECRET_FIELDS = List.of(
            "DB_HOST_AIVEN", "DB_PORT_AIVEN", "DB_NAME_AIVEN_PLATFORM", "DB_USER_AIVEN",
            "DB_PASSWORD_AIVEN", "JWT_SECRET", "SUPER_ADMIN_EMAIL", "SUPER_ADMIN_NAME",
            "SUPER_ADMIN_PASSWORD", "ACCOUNT_PASSWORD_ENCRYPTION_KEY");

    private final EnvironmentRepository repository;
    private final AccountPasswordCipher cipher;

    public EnvironmentService(EnvironmentRepository repository, AccountPasswordCipher cipher) {
        this.repository = repository;
        this.cipher = cipher;
    }

    @Transactional(readOnly = true)
    public List<EnvironmentResponse> getAll(boolean includeDeleted) {
        List<Environment> rows = includeDeleted
                ? repository.findAllByOrderByCreatedAtDesc()
                : repository.findByDeletedAtIsNullOrderByLastModifiedAtDesc();
        return rows.stream().map(EnvironmentResponse::new).toList();
    }

    @Transactional(readOnly = true)
    public EnvironmentResponse getById(UUID id) { return new EnvironmentResponse(findActive(id)); }

    @Transactional(readOnly = true)
    public Map<String, String> reveal(UUID id) {
        return decode(findActive(id).getPasswordCiphertext());
    }

    public EnvironmentResponse create(EnvironmentRequest request) {
        Map<String, String> values = readValues(request);
        validateAll(values);
        Environment saved = repository.save(new Environment(clean(request.getName()),
                cleanOptional(request.getDescription()), encode(values)));
        return new EnvironmentResponse(saved);
    }

    public EnvironmentResponse update(UUID id, EnvironmentRequest request) {
        Environment environment = findActive(id);
        Map<String, String> values = decode(environment.getPasswordCiphertext());
        Map<String, String> updates = readValues(request);
        updates.forEach((key, value) -> {
            if (value != null && !value.isBlank()) values.put(key, value.trim());
        });
        validateAll(values);
        environment.update(clean(request.getName()), cleanOptional(request.getDescription()), encode(values));
        return new EnvironmentResponse(repository.save(environment));
    }

    public void delete(UUID id) {
        Environment environment = findActive(id);
        environment.softDelete();
        repository.save(environment);
    }

    public EnvironmentResponse restore(UUID id) {
        Environment environment = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Environnement introuvable : " + id));
        if (environment.getDeletedAt() == null) return new EnvironmentResponse(environment);
        environment.restore();
        return new EnvironmentResponse(repository.save(environment));
    }

    private Map<String, String> readValues(EnvironmentRequest request) {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("DB_HOST_AIVEN", request.getDbHostAiven());
        values.put("DB_PORT_AIVEN", request.getDbPortAiven());
        values.put("DB_NAME_AIVEN_PLATFORM", request.getDbNameAivenPlatform());
        values.put("DB_USER_AIVEN", request.getDbUserAiven());
        values.put("DB_PASSWORD_AIVEN", request.getDbPasswordAiven());
        values.put("JWT_SECRET", request.getJwtSecret());
        values.put("SUPER_ADMIN_EMAIL", request.getSuperAdminEmail());
        values.put("SUPER_ADMIN_NAME", request.getSuperAdminName());
        values.put("SUPER_ADMIN_PASSWORD", request.getSuperAdminPassword());
        values.put("ACCOUNT_PASSWORD_ENCRYPTION_KEY", request.getAccountPasswordEncryptionKey());
        return values;
    }

    private void validateAll(Map<String, String> values) {
        for (String field : SECRET_FIELDS) {
            if (values.get(field) == null || values.get(field).isBlank()) {
                throw new IllegalArgumentException("La valeur " + field + " est obligatoire.");
            }
        }
        try {
            int port = Integer.parseInt(values.get("DB_PORT_AIVEN").trim());
            if (port < 1 || port > 65535) throw new NumberFormatException();
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("DB_PORT_AIVEN doit être un port compris entre 1 et 65535.");
        }
        try {
            byte[] jwtKey = Base64.getDecoder().decode(values.get("JWT_SECRET"));
            if (jwtKey.length != 32) throw new IllegalArgumentException();
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("JWT_SECRET doit être une clé Base64 valide de 32 octets.");
        }
        if (values.get("ACCOUNT_PASSWORD_ENCRYPTION_KEY").length() < 32) {
            throw new IllegalArgumentException("ACCOUNT_PASSWORD_ENCRYPTION_KEY doit contenir au moins 32 caractères.");
        }
        if (!values.get("SUPER_ADMIN_EMAIL").matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("SUPER_ADMIN_EMAIL doit être une adresse e-mail valide.");
        }
    }

    private String encode(Map<String, String> values) {
        StringBuilder payload = new StringBuilder("environment:v1\n");
        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        for (String key : SECRET_FIELDS) {
            String encodedValue = encoder.encodeToString(values.get(key).getBytes(StandardCharsets.UTF_8));
            payload.append(key).append('=').append(encodedValue).append('\n');
        }
        return cipher.encrypt(payload.toString());
    }

    private Map<String, String> decode(String ciphertext) {
        String payload = cipher.decrypt(ciphertext);
        String[] lines = payload.split("\\n");
        if (lines.length != SECRET_FIELDS.size() + 1 || !"environment:v1".equals(lines[0])) {
            throw new IllegalStateException("Format de configuration d’environnement chiffrée non reconnu.");
        }
        Map<String, String> values = new LinkedHashMap<>();
        Base64.Decoder decoder = Base64.getUrlDecoder();
        for (int i = 0; i < SECRET_FIELDS.size(); i++) {
            String key = SECRET_FIELDS.get(i);
            String prefix = key + "=";
            if (!lines[i + 1].startsWith(prefix)) {
                throw new IllegalStateException("Champ absent de la configuration chiffrée : " + key);
            }
            String value = lines[i + 1].substring(prefix.length());
            values.put(key, new String(decoder.decode(value), StandardCharsets.UTF_8));
        }
        return values;
    }

    private Environment findActive(UUID id) {
        return repository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new EntityNotFoundException("Environnement introuvable : " + id));
    }

    private String clean(String value) { return value.trim(); }
    private String cleanOptional(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
