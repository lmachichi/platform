package com.appsaas.platform.websites.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

/** Site géré à l’échelle globale de la plateforme. */
@Entity
@Table(name = "websites")
public class Website {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    /** Constructeur requis par JPA. */
    protected Website() { }

    /**
     * Crée un site nommé.
     * @param name nom du site.
     */
    public Website(String name) { this.name = name; }

    /**
     * Remplace le nom du site.
     * @param name nouveau nom.
     */
    public void rename(String name) { this.name = name; }

    /** @return UUID du site. */
    public UUID getId() { return id; }

    /** @return nom du site. */
    public String getName() { return name; }
}
