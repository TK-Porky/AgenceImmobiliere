<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="t"  tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<t:layout title="Propriétaires" activeMenu="proprietaires">

    <c:if test="${param.success == '1'}">
        <div class="alert alert-success"><i data-lucide="check-circle-2"></i> Propriétaire enregistré avec succès</div>
    </c:if>
    <c:if test="${param.success == 'deleted'}">
        <div class="alert alert-success"><i data-lucide="trash-2"></i> Propriétaire supprimé avec succès</div>
    </c:if>
    <c:if test="${param.error == 'constraint'}">
        <div class="alert alert-danger"><i data-lucide="x-circle"></i> Impossible de supprimer : ce propriétaire possède encore des biens immobiliers enregistrés.</div>
    </c:if>
    <c:if test="${param.error == 'save'}">
        <div class="alert alert-danger"><i data-lucide="x-circle"></i> Erreur lors de l'enregistrement des données.</div>
    </c:if>

    <div class="page-header">
        <div>
            <h2><i data-lucide='user'></i> Propriétaires</h2>
            <p>${fn:length(proprietaires)} propriétaire(s) enregistré(s)</p>
        </div>
        <a href="${pageContext.request.contextPath}/servlet/proprietaires?action=new"
           class="btn btn-primary">+ Nouveau propriétaire</a>
    </div>

    <!-- Barre de recherche -->
    <form method="get"
          action="${pageContext.request.contextPath}/servlet/proprietaires"
          style="margin-bottom:1rem; display:flex; gap:.5rem; flex-wrap:wrap;">
        <input type="text" name="q" value="${param.q}"
               placeholder="Rechercher par nom, prénom, téléphone..."
               style="flex:1; min-width:220px; padding:.4rem .8rem;
                      border:1px solid var(--gray-200); border-radius:var(--radius-sm);
                      font-size:13px;"/>
        <button type="submit" class="btn btn-ghost"><i data-lucide="search"></i> Rechercher</button>
        <a href="${pageContext.request.contextPath}/servlet/proprietaires"
           class="btn btn-ghost">Réinitialiser</a>
        <a href="${pageContext.request.contextPath}/servlet/proprietaires?export=csv"
           class="btn btn-ghost" style="margin-left:auto;">⬇ Exporter CSV</a>
    </form>

    <div class="card">
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Nom complet</th>
                        <th>Téléphone</th>
                        <th>Email</th>
                        <th>N° Pièce</th>
                        <th>Adresse</th>
                        <th>Biens</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty proprietaires}">
                            <tr><td colspan="8">
                                <div class="empty-state">
                                    <div class="empty-icon"><i data-lucide="user"></i></div>
                                    <p>Aucun propriétaire trouvé</p>
                                </div>
                            </td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="p" items="${proprietaires}">
                                <tr>
                                    <td style="color:var(--gray-400); font-size:12px;">
                                        ${p.id}
                                    </td>
                                    <td>
                                        <div style="display:flex; align-items:center; gap:8px;">
                                            <%-- Initiales avatar --%>
                                            <div style="width:32px; height:32px; border-radius:50%;
                                                        background:var(--primary-light);
                                                        color:var(--primary);
                                                        display:flex; align-items:center;
                                                        justify-content:center;
                                                        font-size:11px; font-weight:700;
                                                        flex-shrink:0;">
                                                ${fn:substring(p.nom,0,1)}${fn:substring(p.prenom,0,1)}
                                            </div>
                                            <div>
                                                <strong>${p.nom} ${p.prenom}</strong>
                                            </div>
                                        </div>
                                    </td>
                                    <td>${p.telephone}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty p.email}">
                                                <a href="mailto:${p.email}"
                                                   style="color:var(--primary); font-size:13px;">
                                                   ${p.email}
                                                </a>
                                            </c:when>
                                            <c:otherwise>
                                                <span style="color:var(--gray-400);">—</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td><code>${p.numPiece}</code></td>
                                    <td style="max-width:160px; white-space:nowrap;
                                               overflow:hidden; text-overflow:ellipsis;">
                                        <c:choose>
                                            <c:when test="${not empty p.adresse}">
                                                ${p.adresse}
                                            </c:when>
                                            <c:otherwise>
                                                <span style="color:var(--gray-400);">—</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <%-- Nombre de biens rattachés --%>
                                        <span class="badge badge-info">
                                            ${fn:length(p.biens)} bien(s)
                                        </span>
                                    </td>
                                    <td>
                                        <div class="td-actions">
                                            <a href="${pageContext.request.contextPath}/servlet/proprietaires?action=edit&id=${p.id}"
                                               class="btn btn-ghost btn-sm"><i data-lucide="pencil"></i> Modifier</a>
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/servlet/proprietaires"
                                                  onsubmit="return confirm('Supprimer ce propriétaire ? Ses biens seront également affectés.');"
                                                  style="margin:0;">
                                                <input type="hidden" name="action" value="delete"/>
                                                <input type="hidden" name="id"     value="${p.id}"/>
                                                <button type="submit"
                                                        class="btn btn-danger btn-sm"
                                                        style="${fn:length(p.biens) > 0 ? 'opacity:0.5; cursor:not-allowed;' : ''}"
                                                        ${fn:length(p.biens) > 0 ? 'disabled title="Impossible de supprimer : ce propriétaire possède encore des biens."' : ''}>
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
                    <a href="?page=${currentPage - 1}&q=${param.q}"
                       class="page-btn">← Préc.</a>
                </c:if>
                <c:forEach begin="1" end="${totalPages}" var="i">
                    <a href="?page=${i}&q=${param.q}"
                       class="page-btn ${i == currentPage ? 'current' : ''}">${i}</a>
                </c:forEach>
                <c:if test="${currentPage < totalPages}">
                    <a href="?page=${currentPage + 1}&q=${param.q}"
                       class="page-btn">Suiv. →</a>
                </c:if>
            </div>
        </c:if>
    </div>

</t:layout>