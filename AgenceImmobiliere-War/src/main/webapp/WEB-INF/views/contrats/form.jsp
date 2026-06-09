<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<t:layout title="${empty contrat.id ? 'Nouveau contrat' : 'Modifier contrat'}" activeMenu="contrats">

    <div class="page-header">
        <div>
            <h2>${empty contrat.id ? 'Nouveau contrat de bail' : 'Modifier le contrat #'.concat(contrat.id)}</h2>
            <p>Associez un locataire à un bien immobilier</p>
        </div>
        <a href="${pageContext.request.contextPath}/servlet/contrats" class="btn btn-ghost">← Retour</a>
    </div>

    <c:if test="${not empty errors}">
        <div class="alert alert-danger">
            <i data-lucide='x-circle'></i> <c:forEach var="err" items="${errors}">${err}<br/></c:forEach>
        </div>
    </c:if>

    <div class="card">
        <div class="card-header"><i data-lucide="clipboard-list"></i><h3>Informations du contrat</h3></div>
        <div class="card-body">
            <form method="post" action="${pageContext.request.contextPath}/servlet/contrats">
                <input type="hidden" name="action" value="${empty contrat.id ? 'create' : 'update'}"/>
                <input type="hidden" name="id"     value="${contrat.id}"/>

                <div class="form-grid form-grid-2" style="margin-bottom:1rem;">
                    <div class="form-group">
                        <label>Bien immobilier *</label>
                        <select name="bienId" required>
                            <option value="">-- Choisir un bien disponible --</option>
                            <c:forEach var="b" items="${biensDisponibles}">
                                <option value="${b.id}"
                                    ${contrat.bien.id == b.id ? 'selected' : ''}>
                                    [${b.reference}] ${b.adresse} — ${b.loyerMensuelFcfa} FCFA/mois
                                </option>
                            </c:forEach>
                        </select>
                        <span class="form-hint">Seuls les biens au statut "Disponible" sont affichés</span>
                    </div>
                    <div class="form-group">
                        <label>Locataire *</label>
                        <select name="locataireId" required>
                            <option value="">-- Choisir un locataire --</option>
                            <c:forEach var="l" items="${locataires}">
                                <option value="${l.id}"
                                    ${contrat.locataire.id == l.id ? 'selected' : ''}>
                                    ${l.nom} ${l.prenom} — ${l.telephone}
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                </div>

                <div class="form-grid form-grid-3" style="margin-bottom:1rem;">
                    <div class="form-group">
                        <label>Date de début *</label>
                        <input type="date" name="dateDebut"
                               value="${contrat.dateDebut}" required/>
                    </div>
                    <div class="form-group">
                        <label>Date de fin</label>
                        <input type="date" name="dateFin" value="${contrat.dateFin}"/>
                        <span class="form-hint">Laisser vide = durée indéterminée</span>
                    </div>
                    <div class="form-group">
                        <label>Jour d'échéance (1–28)</label>
                        <input type="number" name="jourEcheance" min="1" max="28"
                               value="${empty contrat.jourEcheance ? 5 : contrat.jourEcheance}"/>
                        <span class="form-hint">Jour du mois où le loyer est dû</span>
                    </div>
                </div>

                <div class="form-grid form-grid-2" style="margin-bottom:1rem;">
                    <div class="form-group">
                        <label>Loyer mensuel (FCFA) *</label>
                        <input type="number" step="0.01" name="loyerMensuelFcfa"
                               value="${contrat.loyerMensuelFcfa}"
                               placeholder="Ex: 150000" required/>
                        <span class="form-hint">Peut différer du loyer proposé par le propriétaire</span>
                    </div>
                    <div class="form-group">
                        <label>Statut</label>
                        <select name="statut">
                            <option value="ACTIF"    ${contrat.statut=='ACTIF'   ?'selected':''}>Actif</option>
                            <option value="RESILIE"  ${contrat.statut=='RESILIE' ?'selected':''}>Résilié</option>
                            <option value="EXPIRE"   ${contrat.statut=='EXPIRE'  ?'selected':''}>Expiré</option>
                        </select>
                    </div>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">
                        ${empty contrat.id ? 'Créer le contrat' : 'Mettre à jour'}
                    </button>
                    <c:if test="${not empty contrat.id}">
                        <a href="${pageContext.request.contextPath}/servlet/rapports?type=contrat&export=pdf&id=${contrat.id}"
                           class="btn btn-accent" target="_blank"><i data-lucide="file-text"></i> Générer PDF bail</a>
                    </c:if>
                    <a href="${pageContext.request.contextPath}/servlet/contrats"
                       class="btn btn-ghost">Annuler</a>
                </div>
            </form>
        </div>
    </div>

</t:layout>