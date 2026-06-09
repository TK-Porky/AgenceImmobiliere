<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="t"  tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<t:layout title="Rapport d'occupation" activeMenu="rapports">

    <div class="page-header">
        <div>
            <h2><i data-lucide='trending-up'></i> Taux d'occupation du parc</h2>
            <p>${fn:length(biens)} bien(s) analysé(s)</p>
        </div>
        <div style="display:flex; gap:.5rem;">
            <a href="${pageContext.request.contextPath}/servlet/rapports?type=occupation&export=pdf"
               class="btn btn-accent" target="_blank"><i data-lucide="file-text"></i> Rapport PDF</a>
            <button onclick="window.print()" class="btn btn-ghost"><i data-lucide="printer"></i> Imprimer</button>
        </div>
    </div>

    <!-- ===== STAT CARDS ===== -->
    <div class="stats-grid" style="margin-bottom:1.25rem;">
        <div class="stat-card accent-blue">
            <p class="stat-label">Total biens</p>
            <p class="stat-value">${totalBiens}</p>
            <p class="stat-sub">dans le parc</p>
        </div>
        <div class="stat-card accent-green">
            <p class="stat-label">Biens loués</p>
            <p class="stat-value">${biensLoues}</p>
            <p class="stat-sub">contrats actifs</p>
        </div>
        <div class="stat-card accent-amber">
            <p class="stat-label">Disponibles</p>
            <p class="stat-value">${biensDisponibles}</p>
            <p class="stat-sub">à louer / vendre</p>
        </div>
        <div class="stat-card accent-red">
            <p class="stat-label">Taux d'occupation</p>
            <p class="stat-value">${tauxOccupation}%</p>
            <p class="stat-sub">biens loués / total</p>
        </div>
    </div>

    <!-- ===== BARRE DE PROGRESSION GLOBALE ===== -->
    <div class="card" style="margin-bottom:1.25rem;">
        <div class="card-body">
            <div style="display:flex; justify-content:space-between;
                        align-items:center; margin-bottom:.6rem;">
                <span style="font-size:13px; font-weight:700;">
                    Occupation globale du parc
                </span>
                <span style="font-size:13px; font-weight:700;
                             color:${tauxOccupation >= 80
                                     ? 'var(--success)'
                                     : tauxOccupation >= 50
                                       ? '#854F0B'
                                       : 'var(--danger)'};">
                    ${tauxOccupation}%
                </span>
            </div>
            <div style="width:100%; height:10px; background:var(--gray-100);
                        border-radius:10px; overflow:hidden;">
                <div style="height:100%; border-radius:10px;
                            width:${tauxOccupation}%;
                            background:${tauxOccupation >= 80
                                         ? 'var(--primary)'
                                         : tauxOccupation >= 50
                                           ? 'var(--accent)'
                                           : 'var(--danger)'};
                            transition: width .4s ease;">
                </div>
            </div>
            <!-- Répartition par statut -->
            <div style="display:flex; gap:1.5rem; margin-top:.9rem;
                        flex-wrap:wrap;">
                <span style="font-size:12px; display:flex; align-items:center; gap:5px;">
                    <span style="width:10px; height:10px; border-radius:50%;
                                 background:var(--primary); display:inline-block;"></span>
                    Loué : <strong>${biensLoues}</strong>
                </span>
                <span style="font-size:12px; display:flex; align-items:center; gap:5px;">
                    <span style="width:10px; height:10px; border-radius:50%;
                                 background:var(--success); display:inline-block;"></span>
                    Disponible : <strong>${biensDisponibles}</strong>
                </span>
                <span style="font-size:12px; display:flex; align-items:center; gap:5px;">
                    <span style="width:10px; height:10px; border-radius:50%;
                                 background:var(--accent); display:inline-block;"></span>
                    À vendre : <strong>${biensAVendre}</strong>
                </span>
                <span style="font-size:12px; display:flex; align-items:center; gap:5px;">
                    <span style="width:10px; height:10px; border-radius:50%;
                                 background:var(--gray-400); display:inline-block;"></span>
                    En travaux : <strong>${biensEnTravaux}</strong>
                </span>
            </div>
        </div>
    </div>

    <!-- ===== FILTRES ===== -->
    <form method="get"
          action="${pageContext.request.contextPath}/servlet/rapports"
          style="margin-bottom:1rem; display:flex; gap:.5rem; flex-wrap:wrap;">
        <input type="hidden" name="action" value="occupation"/>
        <select name="statut"
                style="padding:.4rem .7rem; border:1px solid var(--gray-200);
                       border-radius:var(--radius-sm); font-size:13px;">
            <option value="">Tous les statuts</option>
            <option value="DISPONIBLE" ${param.statut=='DISPONIBLE'?'selected':''}>Disponible</option>
            <option value="LOUE"       ${param.statut=='LOUE'      ?'selected':''}>Loué</option>
            <option value="A_VENDRE"   ${param.statut=='A_VENDRE'  ?'selected':''}>À vendre</option>
            <option value="EN_TRAVAUX" ${param.statut=='EN_TRAVAUX'?'selected':''}>En travaux</option>
        </select>
        <select name="typeBien"
                style="padding:.4rem .7rem; border:1px solid var(--gray-200);
                       border-radius:var(--radius-sm); font-size:13px;">
            <option value="">Tous les types</option>
            <option value="APPARTEMENT" ${param.typeBien=='APPARTEMENT'?'selected':''}>Appartement</option>
            <option value="VILLA"       ${param.typeBien=='VILLA'      ?'selected':''}>Villa</option>
            <option value="STUDIO"      ${param.typeBien=='STUDIO'     ?'selected':''}>Studio</option>
            <option value="BUREAU"      ${param.typeBien=='BUREAU'     ?'selected':''}>Bureau</option>
            <option value="MAGASIN"     ${param.typeBien=='MAGASIN'    ?'selected':''}>Magasin</option>
            <option value="TERRAIN"     ${param.typeBien=='TERRAIN'    ?'selected':''}>Terrain</option>
        </select>
        <button type="submit" class="btn btn-ghost"><i data-lucide="search"></i> Filtrer</button>
        <a href="${pageContext.request.contextPath}/servlet/rapports?action=occupation"
           class="btn btn-ghost">Réinitialiser</a>
        <a href="${pageContext.request.contextPath}/servlet/rapports?action=occupation&export=csv&statut=${param.statut}&typeBien=${param.typeBien}"
           class="btn btn-ghost" style="margin-left:auto;">⬇ Exporter CSV</a>
    </form>

    <!-- ===== TABLEAU ===== -->
    <div class="card">
        <div class="card-header">
            <i data-lucide="building-2"></i>
            <h3>Détail des biens</h3>
            <c:if test="${not empty param.statut or not empty param.typeBien}">
                <span class="badge badge-info">
                    Filtre actif —
                    <c:if test="${not empty param.statut}">${param.statut} </c:if>
                    <c:if test="${not empty param.typeBien}">${param.typeBien}</c:if>
                </span>
            </c:if>
        </div>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Référence</th>
                        <th>Type</th>
                        <th>Adresse / Quartier</th>
                        <th>Loyer mensuel</th>
                        <th>Propriétaire</th>
                        <th>Locataire actuel</th>
                        <th>Statut</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty biens}">
                            <tr><td colspan="7">
                                <div class="empty-state">
                                    <div class="empty-icon"><i data-lucide="building"></i></div>
                                    <p>Aucun bien trouvé pour ce filtre</p>
                                </div>
                            </td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="b" items="${biens}">
                                <tr>
                                    <td><code>${b.reference}</code></td>
                                    <td>
                                        <span class="badge badge-gray">
                                            ${b.typeBien}
                                        </span>
                                    </td>
                                    <td>
                                        ${b.adresse}
                                        <c:if test="${not empty b.quartier}">
                                            <br/>
                                            <small style="color:var(--gray-400);">
                                                ${b.quartier}
                                            </small>
                                        </c:if>
                                    </td>
                                    <td>
                                        <strong>${b.loyerMensuelFcfa} FCFA</strong>
                                    </td>
                                    <td>
                                        ${b.proprietaire.nom} ${b.proprietaire.prenom}
                                    </td>
                                    <td>
                                        <%-- Locataire actif via contrat ACTIF --%>
                                        <c:set var="locataireActif" value=""/>
                                        <c:forEach var="ct" items="${b.contrats}">
                                            <c:if test="${ct.statut == 'ACTIF'}">
                                                <c:set var="locataireActif"
                                                       value="${ct.locataire.nom} ${ct.locataire.prenom}"/>
                                            </c:if>
                                        </c:forEach>
                                        <c:choose>
                                            <c:when test="${not empty locataireActif}">
                                                <div style="display:flex; align-items:center; gap:6px;">
                                                    <div style="width:26px; height:26px;
                                                                border-radius:50%;
                                                                background:var(--primary-light);
                                                                color:var(--primary);
                                                                display:flex; align-items:center;
                                                                justify-content:center;
                                                                font-size:10px; font-weight:700;
                                                                flex-shrink:0;">
                                                        ${fn:substring(locataireActif,0,1)}
                                                    </div>
                                                    <span style="font-size:13px;">
                                                        ${locataireActif}
                                                    </span>
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <span style="color:var(--gray-400); font-size:13px;">
                                                    —
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${b.statut == 'DISPONIBLE'}">
                                                <span class="badge badge-success">Disponible</span>
                                            </c:when>
                                            <c:when test="${b.statut == 'LOUE'}">
                                                <span class="badge badge-info">Loué</span>
                                            </c:when>
                                            <c:when test="${b.statut == 'A_VENDRE'}">
                                                <span class="badge badge-warning">À vendre</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-gray">En travaux</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>

        <!-- Pagination -->
        <c:if test="${totalPages > 1}">
            <div class="pagination">
                <c:if test="${currentPage > 1}">
                    <a href="?action=occupation&page=${currentPage - 1}&statut=${param.statut}&typeBien=${param.typeBien}"
                       class="page-btn">← Préc.</a>
                </c:if>
                <c:forEach begin="1" end="${totalPages}" var="i">
                    <a href="?action=occupation&page=${i}&statut=${param.statut}&typeBien=${param.typeBien}"
                       class="page-btn ${i == currentPage ? 'current' : ''}">${i}</a>
                </c:forEach>
                <c:if test="${currentPage < totalPages}">
                    <a href="?action=occupation&page=${currentPage + 1}&statut=${param.statut}&typeBien=${param.typeBien}"
                       class="page-btn">Suiv. →</a>
                </c:if>
            </div>
        </c:if>
    </div>

</t:layout>