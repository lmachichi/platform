package com.appsaas.platform.projects.application;

import com.appsaas.platform.projects.api.ProjectRequest;
import com.appsaas.platform.projects.api.ProjectResponse;
import com.appsaas.platform.projects.domain.Project;
import com.appsaas.platform.projects.infrastructure.ProjectRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Orchestre le CRUD des projets globaux, sans filtrage par tenant. */
@Service
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;

    /** Injecte le repository des projets. */
    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    /**
     * Retourne tous les projets.
     *
     * @return liste éventuellement vide.
     */
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAll() {
        return projectRepository.findAll().stream().map(ProjectResponse::new).toList();
    }

    /**
     * Recherche un projet par UUID.
     *
     * @param id identifiant recherché.
     * @return projet trouvé.
     * @throws EntityNotFoundException si le projet est absent.
     */
    @Transactional(readOnly = true)
    public ProjectResponse getById(UUID id) {
        return new ProjectResponse(findProject(id));
    }

    /**
     * Crée un projet et laisse le domaine fixer sa date de création.
     *
     * @param request nom et description reçus.
     * @return projet persisté.
     */
    public ProjectResponse create(ProjectRequest request) {
        Project project = new Project(request.getName().trim(), normalizeDescription(request.getDescription()));
        return new ProjectResponse(projectRepository.save(project));
    }

    /**
     * Remplace le nom et la description d’un projet existant.
     * L’identifiant et la date de création sont conservés.
     *
     * @param id identifiant du projet.
     * @param request nouvelles valeurs complètes.
     * @return projet mis à jour.
     * @throws EntityNotFoundException si le projet est absent.
     */
    public ProjectResponse update(UUID id, ProjectRequest request) {
        Project project = findProject(id);
        project.updateDetails(request.getName().trim(), normalizeDescription(request.getDescription()));
        return new ProjectResponse(projectRepository.save(project));
    }

    /**
     * Supprime définitivement un projet.
     *
     * @param id identifiant du projet à supprimer.
     * @throws EntityNotFoundException si le projet est absent.
     */
    public void delete(UUID id) {
        projectRepository.delete(findProject(id));
    }

    private Project findProject(UUID id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Projet introuvable : " + id));
    }

    private String normalizeDescription(String description) {
        if (description == null) return null;
        String normalized = description.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}
