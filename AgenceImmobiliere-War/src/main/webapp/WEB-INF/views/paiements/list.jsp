<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="t"  tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<t:layout title="Paiements de loyer" activeMenu="paiements">

    <c:if test="${not empty success}">
        <div class="alert alert-success"><i data-lucide="check-circle-2"></i> ${success}</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger"><i data-lucide="x-circle"></i> ${error}</div>
    </c:if>

    <div class="page-header">
        <div>
            <h2><i data-lucide='banknote'></i> Paiements de loyer</h2>
            <p>${fn:length(paiements)} paiement(s) enregistré(s)</p>
        </div>
        <a href="${pageContext.request.contextPath}/servlet/paiements?action=new"
           class="btn btn-primary">+ Enregistrer un paiement</a>
    </div>

    <!-- Filtres -->
    <form method="get"
          action="${pageContext.request.contextPath}/servlet/paiements"
          style="margin-bottom:1rem; display:flex; gap:.5rem; flex-wrap:wrap;">
        <input type="text" name="q" value="${param.q}"
               placeholder="Rechercher par locataire, N° quittance..."
               style="flex:1; min-width:200px; padding:.4rem .8rem;
                      border:1px solid var(--gray-200);
                      border-radius:var(--radius-sm); font-size:13px;"/>
        <input type="month" name="mois" value="${param.mois}"
               style="padding:.4rem .7rem; border:1px solid var(--gray-200);
                      border-radius:var(--radius-sm); font-size:13px;"
               title="Filtrer par mois concerné"/>
        <select name="mode"
                style="padding:.4rem .7rem; border:1px solid var(--gray-200);
                       border-radius:var(--radius-sm); font-size:13px;">
            <option value="">Tous les modes</option>
            <option value="ESPECES"      ${param.mode=='ESPECES'     ?'selected':''}>Espèces</option>
            <option value="VIREMENT"     ${param.mode=='VIREMENT'    ?'selected':''}>Virement</option>
            <option value="MOBILE_MONEY" ${param.mode=='MOBILE_MONEY'?'selected':''}>Mobile Money</option>
        </select>
        <button type="submit" class="btn btn-ghost"><i data-lucide="search"></i> Filtrer</button>
        <a href="${pageContext.request.contextPath}/servlet/paiements"
           class="btn btn-ghost">Réinitialiser</a>
        <a href="${pageContext.request.contextPath}/servlet/paiements?export=csv&mois=${param.mois}&mode=${param.mode}"
           class="btn btn-ghost" style="margin-left:auto;">⬇ Exporter CSV</a>
    </form>

    <div class="card">
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>N° Quittance</th>
                        <th>Locataire</th>
                        <th>Bien</th>
                        <th>Mois</th>
                        <th>Montant payé</th>
                        <th>Mode</th>
                        <th>Date paiement</th>
                        <th>Pénalité</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty paiements}">
                            <tr><td colspan="9">
                                <div class="empty-state">
                                    <div class="empty-icon"><i data-lucide="banknote"></i></div>
                                    <p>Aucun paiement trouvé pour ce filtre</p>
                                </div>
                            </td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="p" items="${paiements}">
                                <tr>
                                    <td>
                                        <code style="font-size:12px;">
                                            ${p.numeroQuittance}
                                        </code>
                                    </td>
                                    <td>
                                        <div style="display:flex; align-items:center; gap:8px;">
                                            <div style="width:30px; height:30px; border-radius:50%;
                                                        background:var(--primary-light);
                                                        color:var(--primary);
                                                        display:flex; align-items:center;
                                                        justify-content:center;
                                                        font-size:11px; font-weight:700;
                                                        flex-shrink:0;">
                                                ${fn:substring(p.contrat.locataire.nom,0,1)}${fn:substring(p.contrat.locataire.prenom,0,1)}
                                            </div>
                                            <div>
                                                <strong>
                                                    ${p.contrat.locataire.nom}
                                                    ${p.contrat.locataire.prenom}
                                                </strong>
                                                <br/>
                                                <small style="color:var(--gray-400);">
                                                    ${p.contrat.locataire.telephone}
                                                </small>
                                            </div>
                                        </div>
                                    </td>
                                    <td>
                                        <code>${p.contrat.bien.reference}</code>
                                        <br/>
                                        <small style="color:var(--gray-400);">
                                            ${p.contrat.bien.adresse}
                                        </small>
                                    </td>
                                    <td>
                                        <span class="badge badge-info">
                                            ${p.moisConcerne}
                                        </span>
                                    </td>
                                    <td>
                                        <strong style="color:var(--success);">
                                            ${p.montantPaye} FCFA
                                        </strong>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${p.mode == 'MOBILE_MONEY'}">
                                                <span class="badge badge-warning">
                                                    <i data-lucide="smartphone"></i> Mobile Money
                                                </span>
                                            </c:when>
                                            <c:when test="${p.mode == 'VIREMENT'}">
                                                <span class="badge badge-info">
                                                    <i data-lucide="landmark"></i> Virement
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-gray">
                                                    <i data-lucide="banknote"></i> Espèces
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>${p.datePaiement}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${p.penaliteRetard > 0}">
                                                <span class="badge badge-danger">
                                                    +${p.penaliteRetard} FCFA
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-success">—</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <div class="td-actions">
                                            <a href="${pageContext.request.contextPath}/servlet/rapports?type=quittance&export=pdf&id=${p.id}"
                                               class="btn btn-accent btn-sm"
                                               target="_blank"><i data-lucide='receipt-text'></i> Quittance</a>
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/servlet/paiements"
                                                  onsubmit="return confirm('Supprimer ce paiement ? La quittance sera annulée.');"
                                                  style="margin:0;">
                                                <input type="hidden" name="action" value="delete"/>
                                                <input type="hidden" name="id"     value="${p.id}"/>
                                                <button type="submit"
                                                        class="btn btn-danger btn-sm">
                                                    <i data-lucide='trash-2'></i>
                                                </button>
                                            </form>
                                        </div>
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
                    <a href="?page=${currentPage - 1}&q=${param.q}&mois=${param.mois}&mode=${param.mode}"
                       class="page-btn">← Préc.</a>
                </c:if>
                <c:forEach begin="1" end="${totalPages}" var="i">
                    <a href="?page=${i}&q=${param.q}&mois=${param.mois}&mode=${param.mode}"
                       class="page-btn ${i == currentPage ? 'current' : ''}">${i}</a>
                </c:forEach>
                <c:if test="${currentPage < totalPages}">
                    <a href="?page=${currentPage + 1}&q=${param.q}&mois=${param.mois}&mode=${param.mode}"
                       class="page-btn">Suiv. →</a>
                </c:if>
            </div>
        </c:if>
    </div>

</t:layout>