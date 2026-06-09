<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="t"  tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<t:layout title="Contrats de bail" activeMenu="contrats">

    <c:if test="${param.success == '1'}">
        <div class="alert alert-success"><i data-lucide="check-circle-2"></i> Contrat enregistré avec succès</div>
    </c:if>
    <c:if test="${param.success == 'deleted'}">
        <div class="alert alert-success"><i data-lucide="trash-2"></i> Contrat supprimé avec succès</div>
    </c:if>
    <c:if test="${param.error == 'constraint'}">
        <div class="alert alert-danger"><i data-lucide="x-circle"></i> Impossible de supprimer : ce contrat possède des paiements enregistrés.</div>
    </c:if>

    <div class="page-header">
        <div>
            <h2><i data-lucide='file-text'></i> Contrats de bail</h2>
            <p>${fn:length(contrats)} contrat(s) enregistré(s)</p>
        </div>
        <a href="${pageContext.request.contextPath}/servlet/contrats?action=new"
           class="btn btn-primary">+ Nouveau contrat</a>
    </div>

    <!-- Filtres -->
    <form method="get"
          action="${pageContext.request.contextPath}/servlet/contrats"
          style="margin-bottom:1rem; display:flex; gap:.5rem; flex-wrap:wrap;">
        <input type="text" name="q" value="${param.q}"
               placeholder="Rechercher par locataire, bien, référence..."
               style="flex:1; min-width:220px; padding:.4rem .8rem;
                      border:1px solid var(--gray-200);
                      border-radius:var(--radius-sm); font-size:13px;"/>
        <select name="statut"
                style="padding:.4rem .7rem; border:1px solid var(--gray-200);
                       border-radius:var(--radius-sm); font-size:13px;">
            <option value="">Tous les statuts</option>
            <option value="ACTIF"   ${param.statut=='ACTIF'   ?'selected':''}>Actif</option>
            <option value="RESILIE" ${param.statut=='RESILIE' ?'selected':''}>Résilié</option>
            <option value="EXPIRE"  ${param.statut=='EXPIRE'  ?'selected':''}>Expiré</option>
        </select>
        <button type="submit" class="btn btn-ghost"><i data-lucide="search"></i> Filtrer</button>
        <a href="${pageContext.request.contextPath}/servlet/contrats"
           class="btn btn-ghost">Réinitialiser</a>
        <a href="${pageContext.request.contextPath}/servlet/contrats?export=csv"
           class="btn btn-ghost" style="margin-left:auto;">⬇ Exporter CSV</a>
    </form>

    <div class="card">
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Locataire</th>
                        <th>Bien</th>
                        <th>Date début</th>
                        <th>Date fin</th>
                        <th>Loyer FCFA/mois</th>
                        <th>Échéance</th>
                        <th>Statut</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty contrats}">
                            <tr><td colspan="9">
                                <div class="empty-state">
                                    <div class="empty-icon"><i data-lucide="file-text"></i></div>
                                    <p>Aucun contrat trouvé pour ce filtre</p>
                                </div>
                            </td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="c" items="${contrats}">
                                <tr>
                                    <td style="color:var(--gray-400); font-size:12px;">
                                        ${c.id}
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
                                                ${fn:substring(c.locataire.nom,0,1)}${fn:substring(c.locataire.prenom,0,1)}
                                            </div>
                                            <div>
                                                <strong>${c.locataire.nom} ${c.locataire.prenom}</strong>
                                                <br/>
                                                <small style="color:var(--gray-400);">
                                                    ${c.locataire.telephone}
                                                </small>
                                            </div>
                                        </div>
                                    </td>
                                    <td>
                                        <code>${c.bien.reference}</code>
                                        <br/>
                                        <small style="color:var(--gray-400);">
                                            ${c.bien.adresse}
                                        </small>
                                    </td>
                                    <td>${c.dateDebut}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty c.dateFin}">
                                                ${c.dateFin}
                                            </c:when>
                                            <c:otherwise>
                                                <span style="color:var(--gray-400);">
                                                    Indéterminée
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td><strong>${c.loyerMensuelFcfa}</strong></td>
                                    <td>
                                        <span class="badge badge-gray">
                                            Jour ${c.jourEcheance}
                                        </span>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${c.statut == 'ACTIF'}">
                                                <span class="badge badge-success">Actif</span>
                                            </c:when>
                                            <c:when test="${c.statut == 'RESILIE'}">
                                                <span class="badge badge-danger">Résilié</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-gray">Expiré</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <div class="td-actions">
                                            <a href="${pageContext.request.contextPath}/servlet/contrats?action=edit&id=${c.id}"
                                               class="btn btn-ghost btn-sm"><i data-lucide="pencil"></i> Modifier</a>
                                            <a href="${pageContext.request.contextPath}/servlet/rapports?type=contrat&export=pdf&id=${c.id}"
                                               class="btn btn-accent btn-sm"
                                               target="_blank"><i data-lucide='file-text'></i> PDF</a>
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/servlet/contrats"
                                                  onsubmit="return confirm('Supprimer ce contrat ?');"
                                                  style="margin:0;">
                                                <input type="hidden" name="action" value="delete"/>
                                                <input type="hidden" name="id"     value="${c.id}"/>
                                                <button type="submit"
                                                        class="btn btn-danger btn-sm"
                                                        style="${c.statut == 'ACTIF' ? 'opacity:0.5; cursor:not-allowed;' : ''}"
                                                        ${c.statut == 'ACTIF' ? 'disabled title="Impossible de supprimer un contrat ACTIF. Résiliez-le d\'abord."' : ''}>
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
                    <a href="?page=${currentPage - 1}&q=${param.q}&statut=${param.statut}"
                       class="page-btn">← Préc.</a>
                </c:if>
                <c:forEach begin="1" end="${totalPages}" var="i">
                    <a href="?page=${i}&q=${param.q}&statut=${param.statut}"
                       class="page-btn ${i == currentPage ? 'current' : ''}">${i}</a>
                </c:forEach>
                <c:if test="${currentPage < totalPages}">
                    <a href="?page=${currentPage + 1}&q=${param.q}&statut=${param.statut}"
                       class="page-btn">Suiv. →</a>
                </c:if>
            </div>
        </c:if>
    </div>

</t:layout>