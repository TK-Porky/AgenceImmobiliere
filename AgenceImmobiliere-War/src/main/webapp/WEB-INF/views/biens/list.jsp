<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="t"  tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<t:layout title="Biens immobiliers" activeMenu="biens">

    <c:if test="${not empty success}">
        <div class="alert alert-success"><i data-lucide="check-circle-2"></i> ${success}</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger"><i data-lucide="x-circle"></i> ${error}</div>
    </c:if>

    <div class="page-header">
        <div>
            <h2><i data-lucide='building'></i> Biens immobiliers</h2>
            <p>${fn:length(biens)} bien(s) dans le parc</p>
        </div>
        <a href="${pageContext.request.contextPath}/servlet/biens?action=new"
           class="btn btn-primary">+ Nouveau bien</a>
    </div>

    <!-- Filtre par statut -->
    <form method="get"
          action="${pageContext.request.contextPath}/servlet/biens"
          style="margin-bottom:1rem; display:flex; gap:.5rem; flex-wrap:wrap;">
        <select name="statut" class="form-control"
                style="width:auto; padding:.4rem .7rem; border:1px solid var(--gray-200); border-radius:var(--radius-sm); font-size:13px;">
            <option value="">Tous les statuts</option>
            <option value="DISPONIBLE" ${param.statut=='DISPONIBLE'?'selected':''}>Disponible</option>
            <option value="LOUE"       ${param.statut=='LOUE'      ?'selected':''}>Loué</option>
            <option value="A_VENDRE"   ${param.statut=='A_VENDRE'  ?'selected':''}>À vendre</option>
            <option value="EN_TRAVAUX" ${param.statut=='EN_TRAVAUX'?'selected':''}>En travaux</option>
        </select>
        <button type="submit" class="btn btn-ghost">Filtrer</button>
        <a href="${pageContext.request.contextPath}/servlet/biens" class="btn btn-ghost">Réinitialiser</a>
        <a href="${pageContext.request.contextPath}/servlet/biens?export=csv" class="btn btn-ghost" style="margin-left:auto;">⬇ Exporter CSV</a>
    </form>

    <div class="card">
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Référence</th>
                        <th>Type</th>
                        <th>Adresse / Quartier</th>
                        <th>Superficie</th>
                        <th>Loyer FCFA/mois</th>
                        <th>Propriétaire</th>
                        <th>Statut</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty biens}">
                            <tr><td colspan="8">
                                <div class="empty-state">
                                    <div class="empty-icon"><i data-lucide="building"></i></div>
                                    <p>Aucun bien enregistré pour ce filtre</p>
                                </div>
                            </td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="b" items="${biens}">
                                <tr>
                                    <td><code>${b.reference}</code></td>
                                    <td>${b.typeBien}</td>
                                    <td>
                                        ${b.adresse}
                                        <c:if test="${not empty b.quartier}">
                                            <br><small style="color:var(--gray-400);">${b.quartier}</small>
                                        </c:if>
                                    </td>
                                    <td>${b.superficieM2} m²</td>
                                    <td><strong>${b.loyerMensuelFcfa}</strong></td>
                                    <td>${b.proprietaire.nom} ${b.proprietaire.prenom}</td>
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
                                    <td>
                                        <div class="td-actions">
                                            <a href="${pageContext.request.contextPath}/servlet/biens?action=edit&id=${b.id}"
                                               class="btn btn-ghost btn-sm"><i data-lucide="pencil"></i> Modifier</a>
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/servlet/biens"
                                                  onsubmit="return confirm('Supprimer ce bien ?');"
                                                  style="margin:0;">
                                                <input type="hidden" name="action" value="delete"/>
                                                <input type="hidden" name="id"     value="${b.id}"/>
                                                <button type="submit" class="btn btn-danger btn-sm"><i data-lucide="trash-2"></i></button>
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
                <c:forEach begin="1" end="${totalPages}" var="i">
                    <a href="?page=${i}&statut=${param.statut}"
                       class="page-btn ${i == currentPage ? 'current' : ''}">${i}</a>
                </c:forEach>
            </div>
        </c:if>
    </div>

</t:layout>