<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="t"  tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<t:layout title="Locataires" activeMenu="locataires">

    <c:if test="${param.success == '1'}">
        <div class="alert alert-success"><i data-lucide="check-circle-2"></i> Locataire enregistré avec succès</div>
    </c:if>
    <c:if test="${param.success == 'deleted'}">
        <div class="alert alert-success"><i data-lucide="trash-2"></i> Locataire supprimé avec succès</div>
    </c:if>
    <c:if test="${param.error == 'constraint'}">
        <div class="alert alert-danger"><i data-lucide="x-circle"></i> Impossible de supprimer : ce locataire possède des contrats ou des paiements enregistrés.</div>
    </c:if>
    <c:if test="${param.error == 'save'}">
        <div class="alert alert-danger"><i data-lucide="x-circle"></i> Erreur lors de l'enregistrement des données.</div>
    </c:if>

    <div class="page-header">
        <div>
            <h2><i data-lucide='users'></i> Locataires</h2>
            <p>${fn:length(locataires)} locataire(s) enregistré(s)</p>
        </div>
        <a href="${pageContext.request.contextPath}/servlet/locataires?action=new"
           class="btn btn-primary">+ Nouveau locataire</a>
    </div>

    <!-- Barre de recherche -->
    <form method="get"
          action="${pageContext.request.contextPath}/servlet/locataires"
          style="margin-bottom:1rem; display:flex; gap:.5rem; flex-wrap:wrap;">
        <input type="text" name="q" value="${param.q}"
               placeholder="Rechercher par nom, prénom, téléphone..."
               style="flex:1; min-width:220px; padding:.4rem .8rem;
                      border:1px solid var(--gray-200); border-radius:var(--radius-sm);
                      font-size:13px;"/>
        <button type="submit" class="btn btn-ghost"><i data-lucide="search"></i> Rechercher</button>
        <a href="${pageContext.request.contextPath}/servlet/locataires"
           class="btn btn-ghost">Réinitialiser</a>
        <a href="${pageContext.request.contextPath}/servlet/locataires?export=csv"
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
                        <th>Profession</th>
                        <th>Caution versée</th>
                        <th>Contrats</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty locataires}">
                            <tr><td colspan="9">
                                <div class="empty-state">
                                    <div class="empty-icon"><i data-lucide="users"></i></div>
                                    <p>Aucun locataire trouvé</p>
                                </div>
                            </td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="l" items="${locataires}">
                                <tr>
                                    <td style="color:var(--gray-400); font-size:12px;">
                                        ${l.id}
                                    </td>
                                    <td>
                                        <div style="display:flex; align-items:center; gap:8px;">
                                            <div style="width:32px; height:32px; border-radius:50%;
                                                        background:var(--primary-light);
                                                        color:var(--primary);
                                                        display:flex; align-items:center;
                                                        justify-content:center;
                                                        font-size:11px; font-weight:700;
                                                        flex-shrink:0;">
                                                ${fn:substring(l.nom,0,1)}${fn:substring(l.prenom,0,1)}
                                            </div>
                                            <strong>${l.nom} ${l.prenom}</strong>
                                        </div>
                                    </td>
                                    <td>${l.telephone}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty l.email}">
                                                <a href="mailto:${l.email}"
                                                   style="color:var(--primary); font-size:13px;">
                                                   ${l.email}
                                                </a>
                                            </c:when>
                                            <c:otherwise>
                                                <span style="color:var(--gray-400);">—</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td><code>${l.numPiece}</code></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty l.profession}">
                                                ${l.profession}
                                            </c:when>
                                            <c:otherwise>
                                                <span style="color:var(--gray-400);">—</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${l.cautionVersee > 0}">
                                                <span class="badge badge-success">
                                                    ${l.cautionVersee} FCFA
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-gray">0 FCFA</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <%-- Nombre de contrats actifs --%>
                                        <c:set var="nbActifs" value="0"/>
                                        <c:forEach var="c" items="${l.contrats}">
                                            <c:if test="${c.statut == 'ACTIF'}">
                                                <c:set var="nbActifs" value="${nbActifs + 1}"/>
                                            </c:if>
                                        </c:forEach>
                                        <c:choose>
                                            <c:when test="${nbActifs > 0}">
                                                <span class="badge badge-info">
                                                    ${nbActifs} actif(s)
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-gray">
                                                    ${fn:length(l.contrats)} total
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <div class="td-actions">
                                            <a href="${pageContext.request.contextPath}/servlet/locataires?action=edit&id=${l.id}"
                                               class="btn btn-ghost btn-sm"><i data-lucide="pencil"></i> Modifier</a>
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/servlet/locataires"
                                                  onsubmit="return confirm('Supprimer ce locataire ?');"
                                                  style="margin:0;">
                                                <input type="hidden" name="action" value="delete"/>
                                                <input type="hidden" name="id"     value="${l.id}"/>
                                                <button type="submit"
                                                        class="btn btn-danger btn-sm"
                                                        style="${nbActifs > 0 ? 'opacity:0.5; cursor:not-allowed;' : ''}"
                                                        ${nbActifs > 0 ? 'disabled title="Impossible de supprimer : ce locataire possède un contrat en cours."' : ''}>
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