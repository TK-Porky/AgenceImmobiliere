<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="t"  tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<t:layout title="Loyers mensuels" activeMenu="paiements">

    <div class="page-header">
        <div>
            <h2><i data-lucide='bar-chart-3'></i> Loyers mensuels</h2>
            <p>Récapitulatif collecte vs attendu par mois</p>
        </div>
        <a href="${pageContext.request.contextPath}/servlet/rapports?type=loyers&export=pdf"
           class="btn btn-accent" target="_blank"><i data-lucide="file-text"></i> Rapport PDF</a>
    </div>

    <!-- Filtre mois -->
    <form method="get"
          action="${pageContext.request.contextPath}/servlet/rapports"
          style="margin-bottom:1rem; display:flex; gap:.5rem; flex-wrap:wrap;">
        <input type="hidden" name="type" value="loyers"/>
        <input type="month" name="moisDebut" value="${param.moisDebut}"
               style="padding:.4rem .7rem; border:1px solid var(--gray-200);
                      border-radius:var(--radius-sm); font-size:13px;"/>
        <input type="month" name="moisFin" value="${param.moisFin}"
               style="padding:.4rem .7rem; border:1px solid var(--gray-200);
                      border-radius:var(--radius-sm); font-size:13px;"/>
        <button type="submit" class="btn btn-ghost"><i data-lucide="search"></i> Filtrer</button>
        <a href="${pageContext.request.contextPath}/servlet/rapports?type=loyers"
           class="btn btn-ghost">Réinitialiser</a>
        <a href="${pageContext.request.contextPath}/servlet/rapports?type=loyers&export=csv"
           class="btn btn-ghost" style="margin-left:auto;">⬇ Exporter CSV</a>
    </form>

    <!-- Cartes résumé du mois courant -->
    <div class="stats-grid" style="margin-bottom:1.25rem;">
        <div class="stat-card accent-green">
            <p class="stat-label">Total collecté</p>
            <p class="stat-value">${totalCollecte}</p>
            <p class="stat-sub">FCFA sur la période</p>
        </div>
        <div class="stat-card accent-amber">
            <p class="stat-label">Total attendu</p>
            <p class="stat-value">${totalAttendu}</p>
            <p class="stat-sub">FCFA sur la période</p>
        </div>
        <div class="stat-card accent-blue">
            <p class="stat-label">Taux de collecte</p>
            <p class="stat-value">${tauxCollecte}%</p>
            <p class="stat-sub">collecté / attendu</p>
        </div>
        <div class="stat-card accent-red">
            <p class="stat-label">Reste à percevoir</p>
            <p class="stat-value">${resteAPercevoir}</p>
            <p class="stat-sub">FCFA non encaissés</p>
        </div>
    </div>

    <div class="card">
        <div class="card-header">
            <i data-lucide="calendar"></i>
            <h3>Détail par mois</h3>
        </div>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Mois</th>
                        <th>Nb paiements</th>
                        <th>Total collecté (FCFA)</th>
                        <th>Total attendu (FCFA)</th>
                        <th>Écart (FCFA)</th>
                        <th>Taux</th>
                        <th>Détail</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty loyersMensuel}">
                            <tr><td colspan="7">
                                <div class="empty-state">
                                    <div class="empty-icon"><i data-lucide="bar-chart-3"></i></div>
                                    <p>Aucune donnée pour cette période</p>
                                </div>
                            </td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="lm" items="${loyersMensuel}">
                                <tr>
                                    <td>
                                        <strong>${lm.moisConcerne}</strong>
                                    </td>
                                    <td>
                                        <span class="badge badge-info">
                                            ${lm.nbPaiements} paiement(s)
                                        </span>
                                    </td>
                                    <td>
                                        <strong style="color:var(--success);">
                                            ${lm.totalCollecte} FCFA
                                        </strong>
                                    </td>
                                    <td>${lm.totalAttendu} FCFA</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${lm.totalCollecte >= lm.totalAttendu}">
                                                <span class="badge badge-success">
                                                    +${lm.totalCollecte - lm.totalAttendu} FCFA
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-danger">
                                                    -${lm.totalAttendu - lm.totalCollecte} FCFA
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <%-- Barre de progression visuelle --%>
                                        <c:set var="taux"
                                               value="${lm.totalAttendu > 0
                                                        ? (lm.totalCollecte * 100 / lm.totalAttendu)
                                                        : 0}"/>
                                        <div style="display:flex; align-items:center; gap:6px;">
                                            <div style="flex:1; height:6px; background:var(--gray-100);
                                                        border-radius:10px; overflow:hidden; min-width:60px;">
                                                <div style="height:100%; border-radius:10px;
                                                            width:${taux > 100 ? 100 : taux}%;
                                                            background:${taux >= 100
                                                                         ? 'var(--success)'
                                                                         : taux >= 70
                                                                           ? 'var(--accent)'
                                                                           : 'var(--danger)'};"></div>
                                            </div>
                                            <span style="font-size:12px; font-weight:700;
                                                         color:${taux >= 100
                                                                  ? 'var(--success)'
                                                                  : taux >= 70
                                                                    ? '#854F0B'
                                                                    : 'var(--danger)'};">
                                                ${taux}%
                                            </span>
                                        </div>
                                    </td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/servlet/paiements?mois=${lm.moisConcerne}"
                                           class="btn btn-ghost btn-sm">Voir</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>

        <c:if test="${totalPages > 1}">
            <div class="pagination">
                <c:if test="${currentPage > 1}">
                    <a href="?type=loyers&page=${currentPage - 1}&moisDebut=${param.moisDebut}&moisFin=${param.moisFin}"
                       class="page-btn">← Préc.</a>
                </c:if>
                <c:forEach begin="1" end="${totalPages}" var="i">
                    <a href="?type=loyers&page=${i}&moisDebut=${param.moisDebut}&moisFin=${param.moisFin}"
                       class="page-btn ${i == currentPage ? 'current' : ''}">${i}</a>
                </c:forEach>
                <c:if test="${currentPage < totalPages}">
                    <a href="?type=loyers&page=${currentPage + 1}&moisDebut=${param.moisDebut}&moisFin=${param.moisFin}"
                       class="page-btn">Suiv. →</a>
                </c:if>
            </div>
        </c:if>
    </div>

</t:layout>