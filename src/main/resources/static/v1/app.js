/* Interface Platform : JavaScript sans dépendance, servi par Spring Boot. */
(() => {
  "use strict";

  const app = document.querySelector("#app");
  const toastRoot = document.querySelector("#toast-root");
  const modalRoot = document.querySelector("#modal-root");
  const TOKEN_KEY = "platform.accessToken";
  const ROLE_LABELS = { SUPER_ADMIN: "Super administrateur", OWNER: "Propriétaire", ADMIN: "Administrateur", USER: "Utilisateur" };
  const STATUS_LABELS = { ACTIVE: "Actif", SUSPENDED: "Suspendu", INACTIVE: "Inactif", BLOCKED: "Bloqué" };
  const icons = {
    mark: '<svg viewBox="0 0 24 24" fill="none" aria-hidden="true"><path d="M4 12.4 9.1 17 20 6.8" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"/><path d="M12 3.5 20.5 7v5.2c0 4.4-3.2 7.2-8.5 9.3-5.3-2.1-8.5-4.9-8.5-9.3V7L12 3.5Z" stroke="currentColor" stroke-width="1.5" stroke-linejoin="round"/></svg>',
    grid: '<svg viewBox="0 0 24 24" fill="none"><rect x="3.5" y="3.5" width="7" height="7" rx="1.5" stroke="currentColor" stroke-width="1.7"/><rect x="13.5" y="3.5" width="7" height="7" rx="1.5" stroke="currentColor" stroke-width="1.7"/><rect x="3.5" y="13.5" width="7" height="7" rx="1.5" stroke="currentColor" stroke-width="1.7"/><rect x="13.5" y="13.5" width="7" height="7" rx="1.5" stroke="currentColor" stroke-width="1.7"/></svg>',
    users: '<svg viewBox="0 0 24 24" fill="none"><circle cx="9" cy="8" r="3.5" stroke="currentColor" stroke-width="1.7"/><path d="M2.8 20c.4-3.3 2.6-5 6.2-5s5.8 1.7 6.2 5M16 4.8a3.4 3.4 0 0 1 0 6.5M17 15c2.5.3 3.8 2 4.2 4.6" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"/></svg>',
    building: '<svg viewBox="0 0 24 24" fill="none"><path d="M4 20V5.5L12 3l8 2.5V20M2.5 20h19M8 8h1m6 0h1M8 12h1m6 0h1m-6 8v-4h4v4" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/></svg>',
    search: '<svg viewBox="0 0 24 24" fill="none"><circle cx="10.8" cy="10.8" r="6.8" stroke="currentColor" stroke-width="1.7"/><path d="m16 16 4.5 4.5" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"/></svg>',
    plus: '<svg viewBox="0 0 24 24" fill="none"><path d="M12 5v14M5 12h14" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/></svg>',
    info: '<svg viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="9" stroke="currentColor" stroke-width="1.7"/><path d="M12 11v5m0-8h.01" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"/></svg>',
    logout: '<svg viewBox="0 0 24 24" fill="none"><path d="M10 5H5.5A1.5 1.5 0 0 0 4 6.5v11A1.5 1.5 0 0 0 5.5 19H10m4-3 4-4-4-4m4 4H9" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/></svg>',
    close: '<svg viewBox="0 0 24 24" fill="none"><path d="m6 6 12 12M18 6 6 18" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/></svg>',
    eye: '<svg viewBox="0 0 24 24" fill="none"><path d="M2.5 12s3.2-6 9.5-6 9.5 6 9.5 6-3.2 6-9.5 6-9.5-6-9.5-6Z" stroke="currentColor" stroke-width="1.6"/><circle cx="12" cy="12" r="2.5" stroke="currentColor" stroke-width="1.6"/></svg>',
    refresh: '<svg viewBox="0 0 24 24" fill="none"><path d="M20 7v5h-5M4 17v-5h5m-3.2-3A7 7 0 0 1 18 7l2 5M4 12l2 5a7 7 0 0 0 12.2-2" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/></svg>'
  };

  const state = { token: sessionStorage.getItem(TOKEN_KEY), user: null, page: "overview", authMode: "login", tenants: [], projects: [], websites: [], accounts: [], environments: [], showDeletedEnvironments: false, users: [], selectedTenant: null, filter: "", loading: false };
  const environmentSecretFields = [
    { prop: "dbHostAiven", key: "DB_HOST_AIVEN", label: "Hôte de la base" },
    { prop: "dbPortAiven", key: "DB_PORT_AIVEN", label: "Port de la base" },
    { prop: "dbNameAivenPlatform", key: "DB_NAME_AIVEN_PLATFORM", label: "Nom de la base" },
    { prop: "dbUserAiven", key: "DB_USER_AIVEN", label: "Utilisateur de la base" },
    { prop: "dbPasswordAiven", key: "DB_PASSWORD_AIVEN", label: "Mot de passe de la base" },
    { prop: "jwtSecret", key: "JWT_SECRET", label: "Clé JWT (Base64, 32 octets)" },
    { prop: "superAdminEmail", key: "SUPER_ADMIN_EMAIL", label: "E-mail SUPER_ADMIN" },
    { prop: "superAdminName", key: "SUPER_ADMIN_NAME", label: "Nom SUPER_ADMIN" },
    { prop: "superAdminPassword", key: "SUPER_ADMIN_PASSWORD", label: "Mot de passe SUPER_ADMIN" },
    { prop: "accountPasswordEncryptionKey", key: "ACCOUNT_PASSWORD_ENCRYPTION_KEY", label: "Clé de chiffrement des comptes" }
  ];

  function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, ch => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[ch]);
  }

  function decodeToken(token) {
    try {
      const part = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
      const binary = atob(part.padEnd(Math.ceil(part.length / 4) * 4, "="));
      return JSON.parse(decodeURIComponent(Array.from(binary, c => `%${c.charCodeAt(0).toString(16).padStart(2, "0")}`).join("")));
    } catch { return null; }
  }

  function setToken(token) {
    state.token = token;
    sessionStorage.setItem(TOKEN_KEY, token);
    state.user = decodeToken(token);
  }

  function getRole() { return state.user?.role || ""; }
  function isPlatformAdmin() { return getRole() === "SUPER_ADMIN"; }
  function hasTenantAccess() { return ["OWNER", "ADMIN"].includes(getRole()) && Boolean(state.user?.tenantId); }

  async function api(path, options = {}) {
    const headers = new Headers(options.headers || {});
    if (options.body && !headers.has("Content-Type")) headers.set("Content-Type", "application/json");
    if (state.token) headers.set("Authorization", `Bearer ${state.token}`);
    let response;
    try { response = await fetch(path, { ...options, headers }); }
    catch { throw new Error("Impossible de joindre l’API. Vérifie que Platform est démarrée."); }
    const raw = await response.text();
    let body = null;
    try { body = raw ? JSON.parse(raw) : null; } catch { body = null; }
    if (!response.ok) {
      if (response.status === 401 && !path.endsWith("/login")) {
        clearSession();
      }
      const message = body?.message || (body?.errors ? Object.values(body.errors).join(" · ") : null) || `La requête a échoué (${response.status}).`;
      throw new Error(message);
    }
    return body;
  }

  function toast(message, kind = "success") {
    const node = document.createElement("div");
    node.className = `toast ${kind}`;
    node.textContent = message;
    toastRoot.append(node);
    setTimeout(() => node.remove(), 4200);
  }

  function initials(name, email) {
    const source = name || email || "P";
    const parts = source.trim().split(/[\s@._-]+/).filter(Boolean);
    return (parts.length > 1 ? parts[0][0] + parts[1][0] : source.slice(0, 2)).toUpperCase();
  }

  function formatDate(value, withTime = false) {
    if (!value) return "—";
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return escapeHtml(value);
    return new Intl.DateTimeFormat("fr-FR", withTime ? { dateStyle: "medium", timeStyle: "short" } : { dateStyle: "medium" }).format(date);
  }

  function statusBadge(status) {
    const safe = String(status || "INACTIVE").toLowerCase();
    return `<span class="badge badge-${escapeHtml(safe)}">${escapeHtml(STATUS_LABELS[status] || status || "Inconnu")}</span>`;
  }

  function roleBadge(role) {
    return `<span class="badge badge-role">${escapeHtml(ROLE_LABELS[role] || role || "—")}</span>`;
  }

  function logo(inverse = false) {
    return `<div class="brand ${inverse ? "inverse" : ""}"><span class="brand-mark">${icons.mark}</span><span>platform</span></div>`;
  }

  function renderAuth() {
    const registering = state.authMode === "register";
    app.innerHTML = `
      <main class="auth-shell">
        <aside class="auth-story">
          ${logo(true)}
          <div class="story-content">
            <div class="story-kicker">Votre espace, en toute clarté</div>
            <h1>Une plateforme.<br><span>Toutes vos équipes.</span></h1>
            <p class="story-copy">Gérez vos espaces, vos collaborateurs et leurs accès depuis un seul tableau de bord pensé pour avancer sereinement.</p>
            <div class="story-metrics"><div class="story-metric"><strong>Simple</strong><span>à prendre en main</span></div><div class="story-metric"><strong>Sécurisé</strong><span>par rôle et par espace</span></div></div>
          </div>
          <div class="auth-foot"><span>© ${new Date().getFullYear()} Platform</span><span>Votre plateforme de gestion</span></div>
        </aside>
        <section class="auth-main"><div class="auth-card">
          <div class="auth-mobile-brand">${logo()}</div>
          <div class="eyebrow">${registering ? "Commencer" : "Espace sécurisé"}</div>
          <h2>${registering ? "Créez votre espace" : "Ravi de vous revoir"}</h2>
          <p class="auth-intro">${registering ? "Inscrivez votre entreprise et créez le compte de son propriétaire." : "Connectez-vous à votre espace Platform pour continuer."}</p>
          <div class="auth-tabs" role="tablist" aria-label="Choisir une action">
            <button type="button" class="auth-tab ${!registering ? "active" : ""}" data-auth-mode="login" role="tab" aria-selected="${!registering}">Connexion</button>
            <button type="button" class="auth-tab ${registering ? "active" : ""}" data-auth-mode="register" role="tab" aria-selected="${registering}">Créer un espace</button>
          </div>
          <form id="auth-form" class="form-stack" novalidate>
            ${registering ? `
              <div class="field"><label for="company-name">Nom de l’entreprise</label><input id="company-name" name="name" maxlength="150" autocomplete="organization" placeholder="Ex. Atelier Horizon" required></div>
              <div class="field"><label for="owner-name">Votre nom</label><input id="owner-name" name="ownerName" maxlength="150" autocomplete="name" placeholder="Prénom et nom" required></div>` : ""}
            <div class="field"><label for="auth-email">Adresse e-mail</label><input id="auth-email" name="email" type="email" maxlength="180" autocomplete="${registering ? "email" : "username"}" placeholder="vous@entreprise.fr" required></div>
            <div class="field"><label for="auth-password">Mot de passe</label><input id="auth-password" name="password" type="password" minlength="${registering ? "8" : "1"}" maxlength="72" autocomplete="${registering ? "new-password" : "current-password"}" placeholder="${registering ? "8 caractères minimum" : "Votre mot de passe"}" required>${registering ? '<span class="field-hint">Entre 8 et 72 caractères.</span>' : ""}</div>
            <div id="auth-error" class="form-error hidden" role="alert"></div>
            <button class="btn btn-dark btn-full" type="submit">${registering ? "Créer mon espace" : "Se connecter"}<span aria-hidden="true">→</span></button>
          </form>
          <p class="auth-note">${registering ? "Le premier compte de votre entreprise reçoit le rôle Propriétaire." : "En vous connectant, vous acceptez les règles d’accès de votre organisation."}</p>
        </div></section>
      </main>`;
    app.querySelectorAll("[data-auth-mode]").forEach(button => button.addEventListener("click", () => { state.authMode = button.dataset.authMode; renderAuth(); }));
    app.querySelector("#auth-form").addEventListener("submit", handleAuthSubmit);
  }

  async function handleAuthSubmit(event) {
    event.preventDefault();
    const form = event.currentTarget;
    if (!form.reportValidity()) return;
    const data = new FormData(form);
    const button = form.querySelector("button[type=submit]");
    const errorBox = form.querySelector("#auth-error");
    button.disabled = true;
    button.textContent = state.authMode === "register" ? "Création en cours…" : "Connexion…";
    errorBox.classList.add("hidden");
    try {
      if (state.authMode === "register") {
        const result = await api("/api/tenants", { method: "POST", body: JSON.stringify({ name: data.get("name").trim(), ownerName: data.get("ownerName").trim(), ownerEmail: data.get("email").trim(), ownerPassword: data.get("password") }) });
        state.authMode = "login";
        renderAuth();
        app.querySelector("#auth-email").value = result?.ownerEmail || data.get("email");
        toast("Votre espace est créé. Connectez-vous pour continuer.");
        return;
      }
      const result = await api("/api/auth/login", { method: "POST", body: JSON.stringify({ email: data.get("email").trim(), password: data.get("password") }) });
      setToken(result.accessToken);
      if (!state.user?.role) throw new Error("Le jeton reçu ne contient pas de rôle reconnu.");
      state.page = "overview";
      await renderDashboard();
    } catch (error) {
      errorBox.textContent = error.message;
      errorBox.classList.remove("hidden");
      button.disabled = false;
      button.textContent = state.authMode === "register" ? "Créer mon espace →" : "Se connecter →";
    }
  }

  function clearSession() {
    sessionStorage.removeItem(TOKEN_KEY);
    state.token = null;
    state.user = null;
    state.tenants = [];
    state.users = [];
    state.selectedTenant = null;
    renderAuth();
  }

  function shell(content) {
    const role = getRole();
    const navItems = isPlatformAdmin()
      ? [{ id: "overview", label: "Vue d’ensemble", icon: icons.grid }, { id: "tenants", label: "Entreprises", icon: icons.building }, { id: "projects", label: "Projets", icon: icons.grid }, { id: "websites", label: "Sites", icon: icons.building }, { id: "accounts", label: "Comptes", icon: icons.users }, { id: "environments", label: "Environnements", icon: icons.building }]
      : hasTenantAccess()
        ? [{ id: "overview", label: "Vue d’ensemble", icon: icons.grid }, { id: "users", label: "Utilisateurs", icon: icons.users }]
        : [{ id: "overview", label: "Mon espace", icon: icons.grid }];
    const name = state.user?.name || state.user?.email || "Mon compte";
    const workspace = isPlatformAdmin() ? "Administration Platform" : (state.selectedTenant?.name || state.user?.tenantName || "Mon entreprise");
    app.innerHTML = `
      <div class="app-shell">
        <aside class="sidebar">
          ${logo(true)}
          <div class="side-label">Espace de travail</div>
          <nav class="side-nav" aria-label="Navigation principale">${navItems.map(item => `<button class="nav-item ${state.page === item.id ? "active" : ""}" data-page="${item.id}">${item.icon}<span>${item.label}</span></button>`).join("")}</nav>
          <div class="sidebar-bottom">
            <div class="workspace-card"><div class="workspace-label">Connecté à</div><div class="workspace-name">${escapeHtml(workspace)}</div><span class="workspace-role">${escapeHtml(ROLE_LABELS[role] || role)}</span></div>
            <button class="sidebar-help" data-action="logout">${icons.logout}<span>Se déconnecter</span></button>
          </div>
        </aside>
        <section class="main-area">
          <header class="topbar"><div class="breadcrumbs"><span>Platform</span><span>/</span><strong>${escapeHtml(pageTitle())}</strong></div><div class="topbar-actions"><span class="topbar-date">${new Intl.DateTimeFormat("fr-FR", { dateStyle: "full" }).format(new Date())}</span><div class="user-chip"><span class="avatar">${escapeHtml(initials(name, state.user?.email))}</span><span class="user-chip-name">${escapeHtml(name)}</span></div></div></header>
          <main class="content">${content}</main>
        </section>
      </div>`;
    app.querySelectorAll("[data-page]").forEach(button => button.addEventListener("click", () => {
      const page = button.dataset.page;
      const allowed = isPlatformAdmin() ? ["overview", "tenants", "projects", "websites", "accounts", "environments"] : hasTenantAccess() ? ["overview", "users"] : ["overview"];
      if (!allowed.includes(page)) return;
      state.selectedTenant = null;
      state.page = page;
      if (location.hash !== `#${page}`) history.pushState({ page }, "", `#${page}`);
      renderDashboard();
    }));
    app.querySelector("[data-action=logout]")?.addEventListener("click", clearSession);
  }

  function pageTitle() {
    if (state.page === "tenants") return "Entreprises";
    if (state.page === "users") return "Utilisateurs";
    if (state.page === "projects") return "Projets";
    if (state.page === "websites") return "Sites";
    if (state.page === "accounts") return "Comptes";
    if (state.page === "environments") return "Environnements";
    if (state.selectedTenant) return state.selectedTenant.name;
    return isPlatformAdmin() ? "Vue d’ensemble" : "Mon espace";
  }

  async function renderDashboard() {
    if (!state.token || !state.user) { renderAuth(); return; }
    if (isPlatformAdmin()) {
      try {
        [state.tenants, state.projects, state.websites, state.accounts, state.environments] = await Promise.all([
          api("/api/admin/tenants"), api("/api/admin/projects"), api("/api/admin/websites"), api("/api/admin/accounts"),
          api(`/api/admin/environments?includeDeleted=${state.showDeletedEnvironments}`)
        ]);
        state.tenants ||= [];
        state.projects ||= [];
        state.websites ||= [];
        state.accounts ||= [];
        state.environments ||= [];
      }
      catch (error) { shell(errorPanel(error.message, "tenants")); return; }
      if (state.page === "projects") { shell(projectPage()); return; }
      if (state.page === "websites") { shell(websitePage()); return; }
      if (state.page === "accounts") { shell(accountPage()); return; }
      if (state.page === "environments") { shell(environmentPage()); return; }
      if (state.page === "tenants" || state.selectedTenant) {
        if (state.selectedTenant) await loadAdminTenantUsers(state.selectedTenant);
        else shell(tenantPage());
        return;
      }
      shell(adminOverview());
      return;
    }
    if (hasTenantAccess()) {
      if (!state.user.tenantId) { shell(noAccessPanel()); return; }
      state.selectedTenant = state.selectedTenant || { id: state.user.tenantId, name: "Mon entreprise" };
      try { state.users = await api(`/api/tenants/${encodeURIComponent(state.user.tenantId)}/users`) || []; }
      catch (error) { shell(errorPanel(error.message, "users")); return; }
      shell(tenantDashboard());
      return;
    }
    shell(userDashboard());
  }

  function statCard(label, value, foot, icon, tone = "") {
    return `<article class="stat-card"><div class="stat-top"><span>${escapeHtml(label)}</span><span class="stat-icon ${tone}">${icon}</span></div><div class="stat-value">${escapeHtml(value)}</div><div class="stat-foot">${escapeHtml(foot)}</div></article>`;
  }

  function adminOverview() {
    const active = state.tenants.filter(item => item.status === "ACTIVE").length;
    const paused = state.tenants.filter(item => item.status !== "ACTIVE").length;
    return `
      <div class="page-heading"><div><div class="eyebrow">Console centrale</div><h1>Vue d’ensemble</h1><p>Suivez l’activité de toutes les entreprises de la plateforme.</p></div><div class="heading-actions"><button class="btn btn-outline" data-action="refresh">${icons.refresh} Actualiser</button></div></div>
      <section class="stats-grid">${statCard("Entreprises", state.tenants.length, "Tous les espaces enregistrés", icons.building)}${statCard("Projets", state.projects.length, "Projets de la plateforme", icons.grid, "mint")}${statCard("Actives", active, "Accès actuellement actif", icons.users)}${statCard("Suspendues ou inactives", paused, "Périmètre SUPER_ADMIN", icons.info, "amber")}</section>
      <section class="panel"><div class="panel-head"><div><div class="panel-title">Entreprises récentes</div><div class="panel-subtitle">Vue globale de la plateforme</div></div><div class="panel-tools"><label class="search-box">${icons.search}<input data-filter="tenants" placeholder="Rechercher une entreprise" aria-label="Rechercher une entreprise"></label><button class="btn btn-outline btn-small" data-page="tenants">Toutes les entreprises</button></div></div><div data-table-container="tenants">${tenantTable(state.tenants.slice(0, 6))}</div></section>`;
  }

  function tenantPage() {
    return `<div class="page-heading"><div><div class="eyebrow">Console centrale</div><h1>Entreprises</h1><p>Consultez les espaces et gérez leur statut.</p></div><div class="heading-actions"><button class="btn btn-outline" data-action="refresh">${icons.refresh} Actualiser</button></div></div>
      <section class="stats-grid">${statCard("Toutes les entreprises", state.tenants.length, "Espaces recensés", icons.building)}${statCard("Actives", state.tenants.filter(t => t.status === "ACTIVE").length, "Statut actif", icons.users, "mint")}${statCard("À examiner", state.tenants.filter(t => t.status !== "ACTIVE").length, "Suspendues ou inactives", icons.info, "amber")}${statCard("Rôle", "SUPER_ADMIN", "Accès à la plateforme", icons.mark)}</section>
      <section class="panel"><div class="panel-head"><div><div class="panel-title">Toutes les entreprises</div><div class="panel-subtitle">${state.tenants.length} espace(s)</div></div><div class="panel-tools"><label class="search-box">${icons.search}<input data-filter="tenants" placeholder="Nom ou identifiant" aria-label="Rechercher une entreprise"></label></div></div><div data-table-container="tenants">${tenantTable(state.tenants)}</div></section>`;
  }

  function projectPage() {
    return `<div class="page-heading"><div><div class="eyebrow">Console centrale · SUPER_ADMIN</div><h1>Projets</h1><p>Gérez les projets globaux de la plateforme. Ils ne sont associés à aucun tenant.</p></div><div class="heading-actions"><button class="btn btn-outline" data-action="refresh">${icons.refresh} Actualiser</button><button class="btn btn-primary" data-action="create-project">${icons.plus} Nouveau projet</button></div></div>
      <section class="stats-grid">${statCard("Projets", state.projects.length, "Portée globale plateforme", icons.grid)}${statCard("Accès", "SUPER_ADMIN", "CRUD réservé", icons.mark, "mint")}${statCard("Tenants", "Aucun lien", "Affectation non implémentée", icons.building)}</section>
      <section class="panel"><div class="panel-head"><div><div class="panel-title">Tous les projets</div><div class="panel-subtitle">${state.projects.length} projet(s)</div></div><label class="search-box">${icons.search}<input data-filter="projects" placeholder="Rechercher un projet" aria-label="Rechercher un projet"></label></div><div data-table-container="projects">${projectTable(state.projects)}</div></section>`;
  }

  function projectTable(projects) {
    if (!projects.length) return emptyState("Aucun projet", "Créez un projet pour le faire apparaître ici.", icons.grid);
    return `<div class="table-wrap"><table><thead><tr><th>Projet</th><th>Description</th><th>Créé le</th><th></th></tr></thead><tbody>${projects.map(project => `<tr><td><span class="primary-cell">${escapeHtml(project.name)}</span><span class="secondary-cell" title="${escapeHtml(project.id)}">${escapeHtml(String(project.id || "").slice(0, 8))}…</span></td><td>${escapeHtml(project.description || "—")}</td><td>${formatDate(project.createdAt)}</td><td><div class="row-actions"><button class="btn btn-outline btn-small" data-edit-project="${escapeHtml(project.id)}">Modifier</button><button class="btn btn-outline btn-small" data-delete-project="${escapeHtml(project.id)}">Supprimer</button></div></td></tr>`).join("")}</tbody></table></div>`;
  }

  function websitePage() {
    return `<div class="page-heading"><div><div class="eyebrow">Console centrale · SUPER_ADMIN</div><h1>Sites</h1><p>Gérez les sites globaux auxquels les comptes sont rattachés.</p></div><div class="heading-actions"><button class="btn btn-outline" data-action="refresh">${icons.refresh} Actualiser</button><button class="btn btn-primary" data-action="create-website">${icons.plus} Nouveau site</button></div></div>
      <section class="stats-grid">${statCard("Sites", state.websites.length, "Sites globaux", icons.building)}${statCard("Comptes liés", state.accounts.length, "Relation un site par compte", icons.users, "mint")}</section>
      <section class="panel"><div class="panel-head"><div><div class="panel-title">Tous les sites</div><div class="panel-subtitle">${state.websites.length} site(s)</div></div><label class="search-box">${icons.search}<input data-filter="websites" placeholder="Rechercher un site" aria-label="Rechercher un site"></label></div><div data-table-container="websites">${websiteTable(state.websites)}</div></section>`;
  }

  function websiteTable(websites) {
    if (!websites.length) return emptyState("Aucun site", "Créez un site avant d’ajouter des comptes.", icons.building);
    return `<div class="table-wrap"><table><thead><tr><th>Site</th><th>Comptes associés</th><th></th></tr></thead><tbody>${websites.map(website => {
      const count = state.accounts.filter(account => account.websiteId === website.id).length;
      return `<tr><td><span class="primary-cell">${escapeHtml(website.name)}</span><span class="secondary-cell" title="${escapeHtml(website.id)}">${escapeHtml(String(website.id).slice(0, 8))}…</span></td><td>${count}</td><td><div class="row-actions"><button class="btn btn-outline btn-small" data-edit-website="${escapeHtml(website.id)}">Modifier</button><button class="btn btn-outline btn-small" data-delete-website="${escapeHtml(website.id)}">Supprimer</button></div></td></tr>`;
    }).join("")}</tbody></table></div>`;
  }

  function accountPage() {
    return `<div class="page-heading"><div><div class="eyebrow">Console centrale · SUPER_ADMIN</div><h1>Comptes</h1><p>Chaque compte appartient à un seul site existant.</p></div><div class="heading-actions"><button class="btn btn-outline" data-action="refresh">${icons.refresh} Actualiser</button><button class="btn btn-primary" data-action="create-account" ${state.websites.length ? "" : "disabled"}>${icons.plus} Nouveau compte</button></div></div>
      ${state.websites.length ? "" : `<div class="info-banner">${icons.info}<span>Créez d’abord un site pour pouvoir lui associer un compte.</span></div>`}
      <section class="stats-grid">${statCard("Comptes", state.accounts.length, "Tous les comptes globaux", icons.users)}${statCard("Sites disponibles", state.websites.length, "Sites de rattachement", icons.building, "mint")}</section>
      <section class="panel"><div class="panel-head"><div><div class="panel-title">Tous les comptes</div><div class="panel-subtitle">${state.accounts.length} compte(s)</div></div><label class="search-box">${icons.search}<input data-filter="accounts" placeholder="Rechercher un compte ou un site" aria-label="Rechercher un compte"></label></div><div data-table-container="accounts">${accountTable(state.accounts)}</div></section>`;
  }

  function accountTable(accounts) {
    if (!accounts.length) return emptyState("Aucun compte", "Les comptes créés apparaîtront ici.", icons.users);
    return `<div class="table-wrap"><table><thead><tr><th>Compte</th><th>Identifiant</th><th>Mot de passe</th><th>Site associé</th><th>Créé le</th><th>Dernière modification</th><th></th></tr></thead><tbody>${accounts.map(account => `<tr><td><span class="primary-cell">${escapeHtml(account.name)}</span><span class="secondary-cell" title="${escapeHtml(account.id)}">${escapeHtml(String(account.id).slice(0, 8))}…</span></td><td>${escapeHtml(account.identifier || "À renseigner")}</td><td>${account.passwordAvailable ? `<code>••••••••</code> <button class="btn btn-outline btn-small" data-reveal-account-password="${escapeHtml(account.id)}">Afficher</button>` : `<span>À redéfinir</span>`}</td><td>${escapeHtml(account.websiteName)}</td><td>${formatDate(account.createdAt, true)}</td><td>${formatDate(account.lastModification, true)}</td><td><div class="row-actions"><button class="btn btn-outline btn-small" data-edit-account="${escapeHtml(account.id)}">Modifier</button><button class="btn btn-outline btn-small" data-delete-account="${escapeHtml(account.id)}">Supprimer</button></div></td></tr>`).join("")}</tbody></table></div>`;
  }

  function environmentPage() {
    const active = state.environments.filter(item => !item.deletedAt).length;
    return `<div class="page-heading"><div><div class="eyebrow">Console centrale · SUPER_ADMIN</div><h1>Environnements</h1><p>Gérez les paramètres de déploiement. Les valeurs sont chiffrées en base et masquées par défaut.</p></div><div class="heading-actions"><button class="btn btn-outline" data-action="refresh">${icons.refresh} Actualiser</button><button class="btn btn-primary" data-action="create-environment">${icons.plus} Nouvel environnement</button></div></div>
      <section class="stats-grid">${statCard("Environnements actifs", active, "Configuration disponible", icons.building)}${statCard("Valeurs chiffrées", "AES-GCM", "Stockage dans password_ciphertext", icons.mark, "mint")}${statCard("Accès", "SUPER_ADMIN", "Valeurs visibles après confirmation", icons.info, "amber")}</section>
      <section class="panel"><div class="panel-head"><div><div class="panel-title">Environnements enregistrés</div><div class="panel-subtitle">${state.environments.length} entrée(s)</div></div><div class="panel-tools"><label class="search-box">${icons.search}<input data-filter="environments" placeholder="Rechercher un environnement" aria-label="Rechercher un environnement"></label><label class="environment-deleted-toggle"><input type="checkbox" data-action="toggle-deleted-environments" ${state.showDeletedEnvironments ? "checked" : ""}> Inclure les supprimés</label></div></div><div data-table-container="environments">${environmentTable(state.environments)}</div></section>`;
  }

  function environmentTable(environments) {
    if (!environments.length) return emptyState("Aucun environnement", "Créez un environnement pour enregistrer ses paramètres chiffrés.", icons.building);
    return `<div class="table-wrap"><table><thead><tr><th>Environnement</th><th>État des valeurs</th><th>Créé le</th><th>Modifié le</th><th>Supprimé le</th><th></th></tr></thead><tbody>${environments.map(environment => `<tr><td><span class="primary-cell">${escapeHtml(environment.name)}</span><span class="secondary-cell">${escapeHtml(environment.description || "Sans description")}</span></td><td>${environment.deletedAt ? `<span class="badge badge-inactive">Supprimé</span>` : environment.secretsAvailable ? `<span class="badge badge-active">Chiffrées</span>` : `<span class="badge badge-blocked">Indisponibles</span>`}</td><td>${formatDate(environment.createdAt, true)}</td><td>${formatDate(environment.lastModifiedAt, true)}</td><td>${environment.deletedAt ? formatDate(environment.deletedAt, true) : "—"}</td><td><div class="row-actions">${environment.deletedAt ? `<button class="btn btn-outline btn-small" data-restore-environment="${escapeHtml(environment.id)}">Restaurer</button>` : `<button class="btn btn-outline btn-small" data-reveal-environment="${escapeHtml(environment.id)}">Afficher</button><button class="btn btn-outline btn-small" data-edit-environment="${escapeHtml(environment.id)}">Modifier</button><button class="btn btn-outline btn-small" data-delete-environment="${escapeHtml(environment.id)}">Supprimer</button>`}</div></td></tr>`).join("")}</tbody></table></div>`;
  }

  function tenantTable(tenants) {
    if (!tenants.length) return emptyState("Aucune entreprise", "Les espaces créés apparaîtront ici.", icons.building);
    return `<div class="table-wrap"><table><thead><tr><th>Entreprise</th><th>Identifiant</th><th>Créée le</th><th>Statut</th><th></th></tr></thead><tbody>${tenants.map(tenant => `<tr>
      <td><span class="primary-cell">${escapeHtml(tenant.name)}</span><span class="secondary-cell">Espace entreprise</span></td>
      <td><span title="${escapeHtml(tenant.id)}">${escapeHtml(String(tenant.id || "").slice(0, 8))}…</span></td>
      <td>${formatDate(tenant.createdAt)}</td><td>${statusBadge(tenant.status)}</td>
      <td><div class="row-actions"><button class="btn btn-outline btn-small" data-open-tenant="${escapeHtml(tenant.id)}">Voir les membres</button><button class="icon-button" title="Modifier le statut" aria-label="Modifier le statut" data-status-tenant="${escapeHtml(tenant.id)}">${icons.refresh}</button></div></td>
    </tr>`).join("")}</tbody></table></div>`;
  }

  async function loadAdminTenantUsers(tenant) {
    try {
      state.users = await api(`/api/admin/tenants/${encodeURIComponent(tenant.id)}/users`) || [];
      shell(adminTenantUsers());
    } catch (error) { shell(errorPanel(error.message, "tenants")); }
  }

  function adminTenantUsers() {
    const tenant = state.selectedTenant;
    return `<div class="page-heading"><div><div class="eyebrow">Entreprise · ${escapeHtml(String(tenant.id).slice(0, 8))}…</div><h1>${escapeHtml(tenant.name)}</h1><p>Liste des comptes associés à cet espace.</p></div><div class="heading-actions"><button class="btn btn-outline" data-action="back-tenants">← Retour</button></div></div>
      <section class="panel"><div class="detail-strip"><span>Statut : <strong>${escapeHtml(STATUS_LABELS[tenant.status] || tenant.status)}</strong></span><span>Créée le : <strong>${formatDate(tenant.createdAt)}</strong></span><span>Membres : <strong>${state.users.length}</strong></span></div><div class="panel-head"><div><div class="panel-title">Membres</div><div class="panel-subtitle">Vue administrateur globale</div></div><label class="search-box">${icons.search}<input data-filter="users" placeholder="Nom ou e-mail" aria-label="Rechercher un membre"></label></div><div data-table-container="users">${userTable(state.users, true)}</div></section>`;
  }

  function tenantDashboard() {
    const isOwner = getRole() === "OWNER";
    const activeCount = state.users.filter(user => user.status === "ACTIVE").length;
    const content = state.page === "users" ? `
      <div class="page-heading"><div><div class="eyebrow">Gestion des accès</div><h1>Utilisateurs</h1><p>Consultez les membres de votre espace et ajoutez un collaborateur.</p></div><button class="btn btn-primary" data-action="focus-create">${icons.plus} Nouvel utilisateur</button></div>
      <div class="user-panel-layout"><section class="panel"><div class="panel-head"><div><div class="panel-title">Membres de l’espace</div><div class="panel-subtitle">${state.users.length} compte(s)</div></div><label class="search-box">${icons.search}<input data-filter="users" placeholder="Nom ou e-mail" aria-label="Rechercher un membre"></label></div><div data-table-container="users">${userTable(state.users, false)}</div></section>${createUserPanel(isOwner)}</div>` : `
      <div class="page-heading"><div><div class="eyebrow">${isOwner ? "Espace propriétaire" : "Espace administrateur"}</div><h1>Bonjour${state.user?.email ? ", " + escapeHtml((state.user.name || state.user.email).split(/[\s@]/)[0]) : ""}.</h1><p>Voici les repères de votre espace de travail.</p></div><div class="heading-actions"><button class="btn btn-primary" data-action="focus-create">${icons.plus} Ajouter un membre</button></div></div>
      <section class="stats-grid">${statCard("Membres", state.users.length, "Dans votre espace", icons.users)}${statCard("Comptes actifs", activeCount, "Statut ACTIVE", icons.mark, "mint")}${statCard("Votre rôle", ROLE_LABELS[getRole()], "Droits appliqués par l’API", icons.info)}${statCard("Votre espace", String(state.user?.tenantId || "").slice(0, 8) + "…", "Identifiant tenant", icons.building)}</section>
      <div class="info-banner">${icons.info}<span><strong>Votre espace est isolé.</strong> Vous ne pouvez consulter que les comptes du tenant lié à votre jeton.</span></div>
      <section class="panel" style="margin-top:16px"><div class="panel-head"><div><div class="panel-title">Membres récents</div><div class="panel-subtitle">Derniers comptes de votre espace</div></div><button class="btn btn-outline btn-small" data-page="users">Gérer les utilisateurs</button></div>${userTable(state.users.slice(0, 5), false)}</section>`;
    return content;
  }

  function userDashboard() {
    return `<div class="page-heading"><div><div class="eyebrow">Votre compte</div><h1>Bienvenue sur Platform.</h1><p>Votre compte est connecté à l’espace de votre organisation.</p></div></div><section class="stats-grid">${statCard("Nom", state.user?.name || "—", "Compte connecté", icons.users)}${statCard("Rôle", ROLE_LABELS[getRole()] || getRole(), "Permissions attribuées", icons.mark)}${statCard("E-mail", state.user?.email || "—", "Identité du compte", icons.info)}${statCard("Accès", "Lecture seule", "Aucune route de gestion exposée à ce rôle", icons.building)}</section><div class="info-banner">${icons.info}<span>Les vues de gestion de membres sont réservées aux rôles <strong>OWNER</strong> et <strong>ADMIN</strong>. Pour faire évoluer vos droits, contactez le propriétaire de votre espace.</span></div>`;
  }

  function createUserPanel(isOwner) {
    const choices = isOwner ? '<option value="USER">Utilisateur</option><option value="ADMIN">Administrateur</option>' : '<option value="USER">Utilisateur</option>';
    return `<aside class="panel create-panel" id="create-user-panel"><h3>Ajouter un membre</h3><p>${isOwner ? "Attribuez le rôle adapté à sa mission." : "En tant qu’administrateur, vous pouvez créer un utilisateur."}</p>
      <form class="form-stack" id="create-user-form" novalidate>
        <div class="field"><label for="new-user-name">Nom complet</label><input id="new-user-name" name="name" maxlength="150" placeholder="Ex. Léa Martin" required></div>
        <div class="field"><label for="new-user-email">Adresse e-mail</label><input id="new-user-email" name="email" type="email" maxlength="180" placeholder="lea@entreprise.fr" required></div>
        <div class="field"><label for="new-user-password">Mot de passe temporaire</label><input id="new-user-password" name="password" type="password" minlength="8" maxlength="72" placeholder="8 caractères minimum" required></div>
        <div class="field"><label for="new-user-role">Rôle</label><select id="new-user-role" name="role">${choices}</select></div>
        <div id="create-user-error" class="form-error hidden" role="alert"></div>
        <button class="btn btn-dark" type="submit">Créer le compte ${icons.plus}</button>
      </form></aside>`;
  }

  function userTable(users, global) {
    if (!users.length) return emptyState("Aucun utilisateur", "Les comptes correspondants apparaîtront ici.", icons.users);
    return `<div class="table-wrap"><table><thead><tr><th>Utilisateur</th>${global ? "<th>Entreprise</th>" : ""}<th>Rôle</th><th>Statut</th><th>Créé le</th>${global ? "<th></th>" : ""}</tr></thead><tbody>${users.map(user => `<tr>
      <td><div class="person-cell"><span class="avatar table-avatar">${escapeHtml(initials(user.name, user.email))}</span><span><span class="primary-cell">${escapeHtml(user.name)}</span><span class="secondary-cell">${escapeHtml(user.email)}</span></span></div></td>
      ${global ? `<td><span class="primary-cell">${escapeHtml(user.tenantName || "Compte plateforme")}</span><span class="secondary-cell">${escapeHtml(String(user.tenantId || "—").slice(0, 8))}${user.tenantId ? "…" : ""}</span></td>` : ""}
      <td>${roleBadge(user.role)}</td><td>${statusBadge(user.status)}</td><td>${formatDate(user.createdAt)}</td>
      ${global ? `<td><div class="row-actions"><button class="icon-button" title="Voir la fiche" aria-label="Voir la fiche utilisateur" data-user-id="${escapeHtml(user.id)}">${icons.eye}</button></div></td>` : ""}
    </tr>`).join("")}</tbody></table></div>`;
  }

  function emptyState(title, message, icon) {
    return `<div class="empty-state"><span class="empty-icon">${icon}</span><strong>${escapeHtml(title)}</strong><p>${escapeHtml(message)}</p></div>`;
  }

  function errorPanel(message, page) {
    return `<div class="page-heading"><div><div class="eyebrow">Connexion à l’API</div><h1>Chargement interrompu</h1><p>Platform n’a pas pu récupérer les informations demandées.</p></div><button class="btn btn-outline" data-action="refresh">${icons.refresh} Réessayer</button></div><div class="form-error">${escapeHtml(message)}</div><div class="info-banner" style="margin-top:14px">${icons.info}<span>Vérifie que l’application Spring Boot est démarrée et que ton jeton est encore valide.</span></div>`;
  }

  function noAccessPanel() {
    return `<div class="page-heading"><div><div class="eyebrow">Accès non configuré</div><h1>Aucun espace associé</h1><p>Ce compte ne porte pas de tenant dans son jeton.</p></div></div><div class="info-banner">${icons.info}<span>Connecte-toi avec un compte lié à une entreprise, ou utilise le compte <strong>SUPER_ADMIN</strong> pour ouvrir la console plateforme.</span></div>`;
  }

  function bindDashboardEvents() {
    app.querySelectorAll('[data-action="refresh"]').forEach(button => button.addEventListener("click", () => renderDashboard()));
    app.querySelectorAll('[data-action="back-tenants"]').forEach(button => button.addEventListener("click", () => { state.selectedTenant = null; state.page = "tenants"; renderDashboard(); }));
    app.querySelectorAll('[data-action="focus-create"]').forEach(button => button.addEventListener("click", () => { state.page = "users"; renderDashboard().then(() => document.querySelector("#new-user-name")?.focus()); }));
    const searchTenants = app.querySelector('[data-filter="tenants"]');
    if (searchTenants) searchTenants.addEventListener("input", () => {
      const q = searchTenants.value.trim().toLocaleLowerCase("fr");
      const filtered = state.tenants.filter(t => `${t.name} ${t.id}`.toLocaleLowerCase("fr").includes(q));
      const container = app.querySelector('[data-table-container="tenants"]');
      if (container) container.innerHTML = tenantTable(state.page === "overview" && !state.selectedTenant ? filtered.slice(0, 6) : filtered);
      bindTableEvents();
    });
    const searchUsers = app.querySelector('[data-filter="users"]');
    if (searchUsers) searchUsers.addEventListener("input", () => {
      const q = searchUsers.value.trim().toLocaleLowerCase("fr");
      const filtered = state.users.filter(u => `${u.name} ${u.email} ${u.role}`.toLocaleLowerCase("fr").includes(q));
      const container = app.querySelector('[data-table-container="users"]');
      if (container) container.innerHTML = userTable(filtered, isPlatformAdmin());
      bindTableEvents();
    });
    const searchProjects = app.querySelector('[data-filter="projects"]');
    if (searchProjects) searchProjects.addEventListener("input", () => {
      const q = searchProjects.value.trim().toLocaleLowerCase("fr");
      const filtered = state.projects.filter(project => `${project.name} ${project.description || ""}`.toLocaleLowerCase("fr").includes(q));
      const container = app.querySelector('[data-table-container="projects"]');
      if (container) container.innerHTML = projectTable(filtered);
      bindTableEvents();
    });
    const searchWebsites = app.querySelector('[data-filter="websites"]');
    if (searchWebsites) searchWebsites.addEventListener("input", () => {
      const q = searchWebsites.value.trim().toLocaleLowerCase("fr");
      const filtered = state.websites.filter(website => website.name.toLocaleLowerCase("fr").includes(q));
      const container = app.querySelector('[data-table-container="websites"]');
      if (container) container.innerHTML = websiteTable(filtered);
      bindTableEvents();
    });
    const searchAccounts = app.querySelector('[data-filter="accounts"]');
    if (searchAccounts) searchAccounts.addEventListener("input", () => {
      const q = searchAccounts.value.trim().toLocaleLowerCase("fr");
      const filtered = state.accounts.filter(account => `${account.name} ${account.identifier} ${account.websiteName}`.toLocaleLowerCase("fr").includes(q));
      const container = app.querySelector('[data-table-container="accounts"]');
      if (container) container.innerHTML = accountTable(filtered);
      bindTableEvents();
    });
    const searchEnvironments = app.querySelector('[data-filter="environments"]');
    if (searchEnvironments) searchEnvironments.addEventListener("input", () => {
      const q = searchEnvironments.value.trim().toLocaleLowerCase("fr");
      const filtered = state.environments.filter(environment => `${environment.name} ${environment.description || ""}`.toLocaleLowerCase("fr").includes(q));
      const container = app.querySelector('[data-table-container="environments"]');
      if (container) container.innerHTML = environmentTable(filtered);
      bindTableEvents();
    });
    app.querySelector('[data-action="toggle-deleted-environments"]')?.addEventListener("change", event => {
      state.showDeletedEnvironments = event.currentTarget.checked;
      renderDashboard();
    });
    app.querySelector('[data-action="create-project"]')?.addEventListener("click", () => openProjectModal());
    app.querySelector('[data-action="create-website"]')?.addEventListener("click", () => openNamedResourceModal("website"));
    app.querySelector('[data-action="create-account"]')?.addEventListener("click", () => openNamedResourceModal("account"));
    app.querySelector('[data-action="create-environment"]')?.addEventListener("click", () => openEnvironmentModal());
    const createForm = app.querySelector("#create-user-form");
    if (createForm) createForm.addEventListener("submit", handleCreateUser);
    bindTableEvents();
  }

  function bindTableEvents() {
    app.querySelectorAll("[data-open-tenant]").forEach(button => {
      if (button.dataset.bound) return;
      button.dataset.bound = "true";
      button.addEventListener("click", () => { const tenant = state.tenants.find(item => item.id === button.dataset.openTenant); if (tenant) { state.selectedTenant = tenant; renderDashboard(); } });
    });
    app.querySelectorAll("[data-status-tenant]").forEach(button => {
      if (button.dataset.bound) return;
      button.dataset.bound = "true";
      button.addEventListener("click", () => openStatusModal(button.dataset.statusTenant));
    });
    app.querySelectorAll("[data-user-id]").forEach(button => {
      if (button.dataset.bound) return;
      button.dataset.bound = "true";
      button.addEventListener("click", () => showUser(button.dataset.userId));
    });
    app.querySelectorAll("[data-edit-project]").forEach(button => {
      if (button.dataset.bound) return;
      button.dataset.bound = "true";
      button.addEventListener("click", () => openProjectModal(button.dataset.editProject));
    });
    app.querySelectorAll("[data-delete-project]").forEach(button => {
      if (button.dataset.bound) return;
      button.dataset.bound = "true";
      button.addEventListener("click", () => deleteProject(button.dataset.deleteProject));
    });
    app.querySelectorAll("[data-edit-website]").forEach(button => {
      if (button.dataset.bound) return;
      button.dataset.bound = "true";
      button.addEventListener("click", () => openNamedResourceModal("website", button.dataset.editWebsite));
    });
    app.querySelectorAll("[data-delete-website]").forEach(button => {
      if (button.dataset.bound) return;
      button.dataset.bound = "true";
      button.addEventListener("click", () => deleteNamedResource("website", button.dataset.deleteWebsite));
    });
    app.querySelectorAll("[data-edit-account]").forEach(button => {
      if (button.dataset.bound) return;
      button.dataset.bound = "true";
      button.addEventListener("click", () => openNamedResourceModal("account", button.dataset.editAccount));
    });
    app.querySelectorAll("[data-delete-account]").forEach(button => {
      if (button.dataset.bound) return;
      button.dataset.bound = "true";
      button.addEventListener("click", () => deleteNamedResource("account", button.dataset.deleteAccount));
    });
    app.querySelectorAll("[data-reveal-account-password]").forEach(button => {
      if (button.dataset.bound) return;
      button.dataset.bound = "true";
      button.addEventListener("click", () => revealAccountPassword(button.dataset.revealAccountPassword));
    });
    app.querySelectorAll("[data-edit-environment]").forEach(button => {
      if (button.dataset.bound) return;
      button.dataset.bound = "true";
      button.addEventListener("click", () => openEnvironmentModal(button.dataset.editEnvironment));
    });
    app.querySelectorAll("[data-reveal-environment]").forEach(button => {
      if (button.dataset.bound) return;
      button.dataset.bound = "true";
      button.addEventListener("click", () => revealEnvironment(button.dataset.revealEnvironment));
    });
    app.querySelectorAll("[data-delete-environment]").forEach(button => {
      if (button.dataset.bound) return;
      button.dataset.bound = "true";
      button.addEventListener("click", () => deleteEnvironment(button.dataset.deleteEnvironment));
    });
    app.querySelectorAll("[data-restore-environment]").forEach(button => {
      if (button.dataset.bound) return;
      button.dataset.bound = "true";
      button.addEventListener("click", () => restoreEnvironment(button.dataset.restoreEnvironment));
    });
  }

  async function revealAccountPassword(id) {
    const account = state.accounts.find(item => item.id === id);
    if (!account || !window.confirm(`Afficher le mot de passe du compte « ${account.name} » ?`)) return;
    try {
      const result = await api(`/api/admin/accounts/${encodeURIComponent(id)}/reveal-password`, { method: "POST", cache: "no-store" });
      modalRoot.innerHTML = `<div class="modal-backdrop" data-close-modal><section class="modal-card" role="dialog" aria-modal="true" aria-labelledby="password-title"><div class="modal-head"><div><h2 id="password-title">Mot de passe du compte</h2><p>${escapeHtml(account.name)} · résultat temporaire</p></div><button class="modal-close" data-close aria-label="Fermer">${icons.close}</button></div><div class="info-banner"><span>Ce secret est affiché après confirmation. Évitez de le copier dans un endroit non sécurisé.</span></div><p><code>${escapeHtml(result.password)}</code></p><div class="modal-actions"><button class="btn btn-dark" data-close>Fermer</button></div></section></div>`;
      modalRoot.querySelectorAll("[data-close]").forEach(button => button.addEventListener("click", closeModal));
      modalRoot.querySelector("[data-close-modal]").addEventListener("click", event => { if (event.target === event.currentTarget) closeModal(); });
    } catch (error) {
      toast(error.message, "error");
    }
  }

  function openNamedResourceModal(kind, resourceId = null) {
    const isWebsite = kind === "website";
    const collection = isWebsite ? state.websites : state.accounts;
    const resource = resourceId ? collection.find(item => item.id === resourceId) : null;
    if (resourceId && !resource) return;
    const editing = Boolean(resource);
    const title = isWebsite ? "site" : "compte";
    const titleCase = isWebsite ? "Site" : "Compte";
    const path = isWebsite ? "/api/admin/websites" : "/api/admin/accounts";
    const passwordRequired = !editing || !resource?.passwordAvailable;
    const websiteField = isWebsite ? "" : `<div class="field"><label for="resource-identifier">Identifiant</label><input id="resource-identifier" name="identifier" required maxlength="180" value="${escapeHtml(resource?.identifier || "")}" placeholder="compte.demo"></div><div class="field"><label for="resource-password">Mot de passe${passwordRequired ? " (requis)" : " (facultatif pour le conserver)"}</label><input id="resource-password" name="password" type="password" autocomplete="new-password" ${passwordRequired ? "required" : ""} minlength="8" maxlength="72" placeholder="${passwordRequired ? "Définir un mot de passe de 8 caractères minimum" : "Vide pour conserver le mot de passe actuel"}"><small>Chiffré en base; visible uniquement via l’action « Afficher » après confirmation du SUPER_ADMIN.${editing && !resource?.passwordAvailable ? " Ancien mot de passe non récupérable : définissez-en un nouveau." : ""}</small></div><div class="field"><label for="resource-website">Site associé</label><select id="resource-website" name="websiteId" required>${state.websites.map(website => `<option value="${escapeHtml(website.id)}" ${resource?.websiteId === website.id ? "selected" : ""}>${escapeHtml(website.name)}</option>`).join("")}</select></div>`;
    const name = isWebsite ? resource?.name : resource?.name;
    modalRoot.innerHTML = `<div class="modal-backdrop" data-close-modal><section class="modal-card" role="dialog" aria-modal="true" aria-labelledby="resource-title"><div class="modal-head"><div><h2 id="resource-title">${editing ? "Modifier le" : "Nouveau"} ${title}</h2><p>Gestion globale · SUPER_ADMIN</p></div><button class="modal-close" data-close aria-label="Fermer">${icons.close}</button></div><form id="resource-form"><div class="field"><label for="resource-name">Nom</label><input id="resource-name" name="name" required maxlength="150" value="${escapeHtml(name || "")}" placeholder="Nom du ${title}"></div>${websiteField}<div id="resource-error" class="form-error hidden" style="margin-top:12px"></div><div class="modal-actions"><button class="btn btn-outline" type="button" data-close>Annuler</button><button class="btn btn-dark" type="submit">${editing ? "Enregistrer" : `Créer le ${title}`}</button></div></form></section></div>`;
    modalRoot.querySelectorAll("[data-close]").forEach(button => button.addEventListener("click", closeModal));
    modalRoot.querySelector("[data-close-modal]").addEventListener("click", event => { if (event.target === event.currentTarget) closeModal(); });
    modalRoot.querySelector("#resource-form").addEventListener("submit", async event => {
      event.preventDefault();
      const form = event.currentTarget;
      if (!form.reportValidity()) return;
      const data = new FormData(form);
      const payload = { name: String(data.get("name")).trim() };
      if (!isWebsite) {
        payload.identifier = String(data.get("identifier")).trim();
        payload.password = String(data.get("password") || "") || null;
        payload.websiteId = data.get("websiteId");
      }
      const button = form.querySelector("button[type=submit]");
      const errorBox = form.querySelector("#resource-error");
      button.disabled = true;
      try {
        const saved = await api(editing ? `${path}/${encodeURIComponent(resource.id)}` : path, { method: editing ? "PUT" : "POST", body: JSON.stringify(payload) });
        if (isWebsite) state.websites = editing ? state.websites.map(item => item.id === saved.id ? saved : item) : [saved, ...state.websites];
        else state.accounts = editing ? state.accounts.map(item => item.id === saved.id ? saved : item) : [saved, ...state.accounts];
        closeModal();
        toast(editing ? `Le ${title} a été modifié.` : `Le ${title} a été créé.`);
        renderDashboard();
      } catch (error) {
        errorBox.textContent = error.message;
        errorBox.classList.remove("hidden");
        button.disabled = false;
      }
    });
    modalRoot.querySelector("#resource-name")?.focus();
  }

  async function deleteNamedResource(kind, resourceId) {
    const isWebsite = kind === "website";
    const collection = isWebsite ? state.websites : state.accounts;
    const resource = collection.find(item => item.id === resourceId);
    if (!resource) return;
    const title = isWebsite ? "site" : "compte";
    if (!window.confirm(`Supprimer définitivement le ${title} « ${resource.name} » ?${isWebsite ? " La suppression est refusée s’il possède des comptes associés." : ""}`)) return;
    const path = isWebsite ? "/api/admin/websites" : "/api/admin/accounts";
    try {
      await api(`${path}/${encodeURIComponent(resourceId)}`, { method: "DELETE" });
      if (isWebsite) state.websites = state.websites.filter(item => item.id !== resourceId);
      else state.accounts = state.accounts.filter(item => item.id !== resourceId);
      toast(`Le ${title} a été supprimé.`);
      renderDashboard();
    } catch (error) { toast(error.message, "error"); }
  }

  function openEnvironmentModal(environmentId = null) {
    const environment = environmentId ? state.environments.find(item => item.id === environmentId) : null;
    if (environmentId && (!environment || environment.deletedAt)) return;
    const editing = Boolean(environment);
    const fieldMarkup = environmentSecretFields.map(field => `<div class="field"><label for="env-${field.prop}">${escapeHtml(field.label)}</label><input id="env-${field.prop}" name="${field.prop}" type="${field.prop.toLowerCase().includes("password") || field.prop.toLowerCase().includes("secret") || field.prop.toLowerCase().includes("key") ? "password" : field.prop === "superAdminEmail" ? "email" : "text"}" autocomplete="new-password" maxlength="4000" ${editing ? "" : "required"} placeholder="${editing ? "Vide pour conserver la valeur actuelle" : `Saisir ${field.key}`}"><small>${escapeHtml(field.key)}</small></div>`).join("");
    modalRoot.innerHTML = `<div class="modal-backdrop" data-close-modal><section class="modal-card modal-card-wide" role="dialog" aria-modal="true" aria-labelledby="environment-title"><div class="modal-head"><div><h2 id="environment-title">${editing ? "Modifier l’environnement" : "Nouvel environnement"}</h2><p>Configuration accessible uniquement au SUPER_ADMIN</p></div><button class="modal-close" data-close aria-label="Fermer">${icons.close}</button></div><form id="environment-form"><div class="field"><label for="environment-name">Nom</label><input id="environment-name" name="name" required maxlength="150" value="${escapeHtml(environment?.name || "")}" placeholder="Production, staging…"></div><div class="field"><label for="environment-description">Description</label><textarea id="environment-description" name="description" rows="2" maxlength="4000" placeholder="Description facultative">${escapeHtml(environment?.description || "")}</textarea></div><div class="info-banner"><span>${editing ? "Laisse les champs secrets vides pour conserver leurs valeurs. Une nouvelle valeur remplace l’ancienne." : "Toutes les valeurs, y compris le nom d’utilisateur et l’e-mail, seront chiffrées dans password_ciphertext."} Elles ne sont jamais renvoyées par la liste.</span></div><h3 class="environment-section-title">Base de données</h3><div class="environment-secret-fields">${fieldMarkup.slice(0, fieldMarkup.indexOf(environmentSecretFields[5] ? "<div class=\"field\"><label for=\"env-jwtSecret\"" : ""))}</div><h3 class="environment-section-title">Application et SUPER_ADMIN</h3><div class="environment-secret-fields">${fieldMarkup.slice(fieldMarkup.indexOf("<div class=\"field\"><label for=\"env-jwtSecret\""))}</div><div id="environment-error" class="form-error hidden" style="margin-top:12px"></div><div class="modal-actions"><button class="btn btn-outline" type="button" data-close>Annuler</button><button class="btn btn-dark" type="submit">${editing ? "Enregistrer" : "Créer l’environnement"}</button></div></form></section></div>`;
    modalRoot.querySelectorAll("[data-close]").forEach(button => button.addEventListener("click", closeModal));
    modalRoot.querySelector("[data-close-modal]").addEventListener("click", event => { if (event.target === event.currentTarget) closeModal(); });
    modalRoot.querySelector("#environment-form").addEventListener("submit", async event => {
      event.preventDefault();
      const form = event.currentTarget;
      if (!form.reportValidity()) return;
      const data = new FormData(form);
      const payload = {
        name: String(data.get("name")).trim(),
        description: String(data.get("description") || "").trim() || null
      };
      environmentSecretFields.forEach(field => { payload[field.prop] = String(data.get(field.prop) || ""); });
      const submit = form.querySelector("button[type=submit]");
      const error = form.querySelector("#environment-error");
      submit.disabled = true;
      try {
        await api(editing ? `/api/admin/environments/${encodeURIComponent(environment.id)}` : "/api/admin/environments", {
          method: editing ? "PUT" : "POST", body: JSON.stringify(payload)
        });
        closeModal();
        toast(editing ? "L’environnement a été modifié." : "L’environnement a été créé.");
        renderDashboard();
      } catch (exception) {
        error.textContent = exception.message;
        error.classList.remove("hidden");
        submit.disabled = false;
      }
    });
    modalRoot.querySelector("#environment-name")?.focus();
  }

  async function revealEnvironment(id) {
    const environment = state.environments.find(item => item.id === id);
    if (!environment || !window.confirm(`Afficher toutes les valeurs secrètes de « ${environment.name} » ?`)) return;
    try {
      const values = await api(`/api/admin/environments/${encodeURIComponent(id)}/reveal`, { method: "POST", cache: "no-store" });
      const rows = environmentSecretFields.map(field => `<tr><th>${escapeHtml(field.key)}</th><td><code>${escapeHtml(values[field.key] || "")}</code></td></tr>`).join("");
      modalRoot.innerHTML = `<div class="modal-backdrop" data-close-modal><section class="modal-card modal-card-wide" role="dialog" aria-modal="true" aria-labelledby="environment-secrets-title"><div class="modal-head"><div><h2 id="environment-secrets-title">Valeurs de l’environnement</h2><p>${escapeHtml(environment.name)} · affichage temporaire</p></div><button class="modal-close" data-close aria-label="Fermer">${icons.close}</button></div><div class="info-banner"><span>Ces valeurs sont sensibles. Ferme cette fenêtre dès que tu as terminé.</span></div><div class="table-wrap environment-secret-table"><table><tbody>${rows}</tbody></table></div><div class="modal-actions"><button class="btn btn-dark" data-close>Fermer</button></div></section></div>`;
      modalRoot.querySelectorAll("[data-close]").forEach(button => button.addEventListener("click", closeModal));
      modalRoot.querySelector("[data-close-modal]").addEventListener("click", event => { if (event.target === event.currentTarget) closeModal(); });
    } catch (error) { toast(error.message, "error"); }
  }

  async function deleteEnvironment(id) {
    const environment = state.environments.find(item => item.id === id);
    if (!environment || !window.confirm(`Supprimer l’environnement « ${environment.name} » ? Il sera archivé et pourra être restauré.`)) return;
    try {
      await api(`/api/admin/environments/${encodeURIComponent(id)}`, { method: "DELETE" });
      toast("L’environnement a été supprimé.");
      renderDashboard();
    } catch (error) { toast(error.message, "error"); }
  }

  async function restoreEnvironment(id) {
    try {
      await api(`/api/admin/environments/${encodeURIComponent(id)}/restore`, { method: "POST" });
      toast("L’environnement a été restauré.");
      renderDashboard();
    } catch (error) { toast(error.message, "error"); }
  }

  function openProjectModal(projectId = null) {
    const project = projectId ? state.projects.find(item => item.id === projectId) : null;
    if (projectId && !project) return;
    const editing = Boolean(project);
    modalRoot.innerHTML = `<div class="modal-backdrop" data-close-modal><section class="modal-card" role="dialog" aria-modal="true" aria-labelledby="project-title"><div class="modal-head"><div><h2 id="project-title">${editing ? "Modifier le projet" : "Nouveau projet"}</h2><p>Projet global · sans association tenant</p></div><button class="modal-close" data-close aria-label="Fermer">${icons.close}</button></div><form id="project-form"><div class="field"><label for="project-name">Nom</label><input id="project-name" name="name" required maxlength="150" value="${escapeHtml(project?.name || "")}" placeholder="Programme Horizon"></div><div class="field"><label for="project-description">Description <span>(facultative)</span></label><textarea id="project-description" name="description" rows="4" placeholder="Objectif ou contexte du projet">${escapeHtml(project?.description || "")}</textarea></div><div id="project-error" class="form-error hidden" style="margin-top:12px"></div><div class="modal-actions"><button class="btn btn-outline" type="button" data-close>Annuler</button><button class="btn btn-dark" type="submit">${editing ? "Enregistrer" : "Créer le projet"}</button></div></form></section></div>`;
    modalRoot.querySelectorAll("[data-close]").forEach(button => button.addEventListener("click", closeModal));
    modalRoot.querySelector("[data-close-modal]").addEventListener("click", event => { if (event.target === event.currentTarget) closeModal(); });
    modalRoot.querySelector("#project-form").addEventListener("submit", async event => {
      event.preventDefault();
      const form = event.currentTarget;
      if (!form.reportValidity()) return;
      const data = new FormData(form);
      const payload = { name: String(data.get("name")).trim(), description: String(data.get("description") || "").trim() || null };
      const button = form.querySelector("button[type=submit]");
      const errorBox = form.querySelector("#project-error");
      button.disabled = true;
      try {
        const saved = await api(editing ? `/api/admin/projects/${encodeURIComponent(project.id)}` : "/api/admin/projects", { method: editing ? "PUT" : "POST", body: JSON.stringify(payload) });
        state.projects = editing ? state.projects.map(item => item.id === saved.id ? saved : item) : [saved, ...state.projects];
        closeModal();
        toast(editing ? "Le projet a été mis à jour." : "Le projet a été créé.");
        renderDashboard();
      } catch (error) {
        errorBox.textContent = error.message;
        errorBox.classList.remove("hidden");
        button.disabled = false;
      }
    });
    modalRoot.querySelector("#project-name")?.focus();
  }

  async function deleteProject(projectId) {
    const project = state.projects.find(item => item.id === projectId);
    if (!project || !window.confirm(`Supprimer définitivement le projet « ${project.name} » ?`)) return;
    try {
      await api(`/api/admin/projects/${encodeURIComponent(projectId)}`, { method: "DELETE" });
      state.projects = state.projects.filter(item => item.id !== projectId);
      toast("Le projet a été supprimé.");
      renderDashboard();
    } catch (error) { toast(error.message, "error"); }
  }

  async function handleCreateUser(event) {
    event.preventDefault();
    const form = event.currentTarget;
    if (!form.reportValidity()) return;
    const data = new FormData(form);
    const button = form.querySelector("button[type=submit]");
    const error = form.querySelector("#create-user-error");
    button.disabled = true;
    button.textContent = "Création…";
    error.classList.add("hidden");
    try {
      const user = await api(`/api/tenants/${encodeURIComponent(state.user.tenantId)}/users`, { method: "POST", body: JSON.stringify({ name: data.get("name").trim(), email: data.get("email").trim(), password: data.get("password"), role: data.get("role") }) });
      toast(`Le compte de ${user.name} a été créé.`);
      state.users = await api(`/api/tenants/${encodeURIComponent(state.user.tenantId)}/users`) || [];
      state.page = "users";
      renderDashboard();
    } catch (e) {
      error.textContent = e.message;
      error.classList.remove("hidden");
      button.disabled = false;
      button.innerHTML = `Créer le compte ${icons.plus}`;
    }
  }

  function openStatusModal(tenantId) {
    const tenant = state.tenants.find(item => item.id === tenantId);
    if (!tenant) return;
    modalRoot.innerHTML = `<div class="modal-backdrop" data-close-modal><section class="modal-card" role="dialog" aria-modal="true" aria-labelledby="status-title"><div class="modal-head"><div><h2 id="status-title">Modifier le statut</h2><p>${escapeHtml(tenant.name)}</p></div><button class="modal-close" data-close>${icons.close}</button></div><form id="status-form"><div class="field"><label for="tenant-status">Statut de l’entreprise</label><select id="tenant-status" name="status"><option value="ACTIVE" ${tenant.status === "ACTIVE" ? "selected" : ""}>Actif</option><option value="SUSPENDED" ${tenant.status === "SUSPENDED" ? "selected" : ""}>Suspendu</option><option value="INACTIVE" ${tenant.status === "INACTIVE" ? "selected" : ""}>Inactif</option></select></div><div id="status-error" class="form-error hidden" style="margin-top:12px"></div><div class="modal-actions"><button class="btn btn-outline" type="button" data-close>Annuler</button><button class="btn btn-dark" type="submit">Enregistrer</button></div></form></section></div>`;
    modalRoot.querySelectorAll("[data-close]").forEach(button => button.addEventListener("click", closeModal));
    modalRoot.querySelector("[data-close-modal]").addEventListener("click", event => { if (event.target === event.currentTarget) closeModal(); });
    modalRoot.querySelector("#status-form").addEventListener("submit", async event => {
      event.preventDefault();
      const status = new FormData(event.currentTarget).get("status");
      try {
        const updated = await api(`/api/admin/tenants/${encodeURIComponent(tenant.id)}/status`, { method: "PATCH", body: JSON.stringify({ status }) });
        state.tenants = state.tenants.map(item => item.id === updated.id ? updated : item);
        if (state.selectedTenant?.id === updated.id) state.selectedTenant = updated;
        closeModal();
        toast("Le statut de l’entreprise a été mis à jour.");
        renderDashboard();
      } catch (error) {
        const box = modalRoot.querySelector("#status-error");
        box.textContent = error.message;
        box.classList.remove("hidden");
      }
    });
  }

  function closeModal() { modalRoot.innerHTML = ""; }

  async function showUser(userId) {
    try {
      const user = await api(`/api/admin/users/${encodeURIComponent(userId)}`);
      modalRoot.innerHTML = `<div class="modal-backdrop" data-close-modal><section class="modal-card" role="dialog" aria-modal="true" aria-labelledby="user-title"><div class="modal-head"><div><h2 id="user-title">Fiche utilisateur</h2><p>Consultation globale · SUPER_ADMIN</p></div><button class="modal-close" data-close>${icons.close}</button></div><div class="detail-strip"><span>Nom : <strong>${escapeHtml(user.name)}</strong></span><span>E-mail : <strong>${escapeHtml(user.email)}</strong></span><span>Rôle : <strong>${escapeHtml(ROLE_LABELS[user.role] || user.role)}</strong></span><span>Statut : <strong>${escapeHtml(STATUS_LABELS[user.status] || user.status)}</strong></span><span>Identifiant : <strong>${escapeHtml(user.id)}</strong></span></div><div class="modal-actions"><button class="btn btn-dark" data-close>Fermer</button></div></section></div>`;
      modalRoot.querySelectorAll("[data-close]").forEach(button => button.addEventListener("click", closeModal));
      modalRoot.querySelector("[data-close-modal]").addEventListener("click", event => { if (event.target === event.currentTarget) closeModal(); });
    } catch (error) { toast(error.message, "error"); }
  }

  function bindAppEvents() { bindDashboardEvents(); }

  async function start() {
    if (state.token) {
      state.user = decodeToken(state.token);
      if (!state.user || Number(state.user.exp) * 1000 <= Date.now()) {
        sessionStorage.removeItem(TOKEN_KEY);
        state.token = null;
        state.user = null;
      }
    }
    if (state.token && state.user?.role) {
      const requestedPage = location.hash.slice(1);
      const allowed = isPlatformAdmin() ? ["overview", "tenants", "projects", "websites", "accounts", "environments"] : hasTenantAccess() ? ["overview", "users"] : ["overview"];
      state.page = allowed.includes(requestedPage) ? requestedPage : "overview";
      if (location.hash !== `#${state.page}`) history.replaceState({ page: state.page }, "", `#${state.page}`);
      await renderDashboard();
    }
    else renderAuth();
  }

  const originalShell = shell;
  shell = function (content) { originalShell(content); bindAppEvents(); };
  window.addEventListener("hashchange", () => {
    if (!state.token || !state.user?.role) return;
    const requestedPage = location.hash.slice(1);
    const allowed = isPlatformAdmin() ? ["overview", "tenants", "projects", "websites", "accounts", "environments"] : hasTenantAccess() ? ["overview", "users"] : ["overview"];
    if (!allowed.includes(requestedPage)) return;
    state.page = requestedPage;
    state.selectedTenant = null;
    renderDashboard();
  });
  if ("serviceWorker" in navigator && location.protocol !== "file:") {
    window.addEventListener("load", () => navigator.serviceWorker.register("/v1/sw.js").catch(() => {}));
  }
  start();
})();
