<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<t:layout title="Tableau de bord" activeMenu="dashboard">

    <!-- Alertes flash -->
    <c:if test="${not empty success}">
        <div class="alert alert-success"><i data-lucide="check-circle-2"></i> ${success}</div>
    </c:if>

    <div class="page-header">
        <div>
            <h2>Tableau de bord</h2>
            <p>Vue d'ensemble de votre parc immobilier</p>
        </div>
    </div>

    <!-- ===== STATISTIQUES ===== -->
    <div class="stats-grid">
        <div class="stat-card accent-green">
            <p class="stat-label">Total biens</p>
            <p class="stat-value">${totalBiens}</p>
            <p class="stat-sub">dans le parc</p>
        </div>
        <div class="stat-card accent-blue">
            <p class="stat-label">Biens loués</p>
            <p class="stat-value">${biensLoues}</p>
            <p class="stat-sub">contrats actifs</p>
        </div>
        <div class="stat-card accent-amber">
            <p class="stat-label">Taux d'occupation</p>
            <p class="stat-value">${tauxOccupation}%</p>
            <p class="stat-sub">du parc loué</p>
        </div>
        <div class="stat-card accent-red">
            <p class="stat-label">Loyers ce mois</p>
            <p class="stat-value">${loyersMois}</p>
            <p class="stat-sub">FCFA collectés</p>
        </div>
    </div>

    <!-- ===== CONTRATS EXPIRANT BIENTÔT ===== -->
    <div class="card" style="margin-bottom:1.25rem;">
        <div class="card-header">
            <i data-lucide="alert-triangle" class="text-warning"></i>
            <h3>Contrats expirant dans 30 jours</h3>
            <a href="${pageContext.request.contextPath}/servlet/contrats"
               class="btn btn-ghost btn-sm">Voir tous</a>
        </div>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Locataire</th>
                        <th>Bien</th>
                        <th>Date fin</th>
                        <th>Loyer/mois</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty contratsExpirants}">
                            <tr><td colspan="5">
                                <div class="empty-state">
                                    <div class="empty-icon"><i data-lucide="check-circle-2"></i></div>
                                    <p>Aucun contrat expirant dans les 30 prochains jours</p>
                                </div>
                            </td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="c" items="${contratsExpirants}">
                                <tr>
                                    <td>${c.locataire.nom} ${c.locataire.prenom}</td>
                                    <td>${c.bien.reference} — ${c.bien.adresse}</td>
                                    <td><span class="badge badge-danger">${c.dateFin}</span></td>
                                    <td>${c.loyerMensuelFcfa} FCFA</td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/servlet/contrats?id=${c.id}"
                                           class="btn btn-ghost btn-sm">Voir</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>

    <!-- ===== DERNIERS PAIEMENTS ===== -->
    <div class="card">
        <div class="card-header">
            <i data-lucide="banknote" class="text-accent"></i>
            <h3>Derniers paiements enregistrés</h3>
            <a href="${pageContext.request.contextPath}/servlet/paiements"
               class="btn btn-ghost btn-sm">Voir tous</a>
        </div>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>N° Quittance</th>
                        <th>Locataire</th>
                        <th>Mois</th>
                        <th>Montant</th>
                        <th>Mode</th>
                        <th>Date</th>
                        <th>PDF</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="p" items="${derniersPaiements}">
                        <tr>
                            <td><code>${p.numeroQuittance}</code></td>
                            <td>${p.contrat.locataire.nom} ${p.contrat.locataire.prenom}</td>
                            <td>${p.moisConcerne}</td>
                            <td><strong>${p.montantPaye} FCFA</strong></td>
                            <td>
                                <c:choose>
                                    <c:when test="${p.mode == 'MOBILE_MONEY'}">
                                        <span class="badge badge-warning">Mobile Money</span>
                                    </c:when>
                                    <c:when test="${p.mode == 'VIREMENT'}">
                                        <span class="badge badge-info">Virement</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-gray">Espèces</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>${p.datePaiement}</td>
                            <td>
                                <a href="${pageContext.request.contextPath}/servlet/paiements?action=quittance&id=${p.id}"
                                   class="btn btn-accent btn-sm" target="_blank"><i data-lucide='file-text'></i> PDF</a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

</t:layout>