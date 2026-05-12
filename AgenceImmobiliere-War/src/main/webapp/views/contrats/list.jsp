<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<t:layout title="Liste des Contrats de Bail">
    <div class="mb-3">
        <a href="${pageContext.request.contextPath}/servlet/contrats?action=new" class="btn btn-primary">
            <i class="bi bi-file-earmark-plus me-1"></i> Nouveau Contrat
        </a>
    </div>

    <div class="card shadow-sm">
        <div class="card-body">
            <table class="table table-hover">
                <thead class="table-light">
                    <tr>
                        <th>ID</th>
                        <th>Locataire</th>
                        <th>Bien</th>
                        <th>Début</th>
                        <th>Fin</th>
                        <th>Loyer</th>
                        <th>Statut</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="c" items="${contrats}">
                        <tr>
                            <td>${c.id}</td>
                            <td>${c.locataire.nom}</td>
                            <td>${c.bien.libelle}</td>
                            <td>${c.dateDebut}</td>
                            <td>${c.dateFin != null ? c.dateFin : 'Indéterminé'}</td>
                            <td>${c.loyerMensuel} CFA</td>
                            <td>
                                <span class="badge ${c.statut == 'ACTIF' ? 'bg-success' : 'bg-secondary'}">
                                    ${c.statut}
                                </span>
                            </td>
                            <td>
                                <a href="${pageContext.request.contextPath}/servlet/contrats?id=${c.id}" class="btn btn-sm btn-outline-info">
                                    <i class="bi bi-eye"></i>
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty contrats}">
                        <tr>
                            <td colspan="8" class="text-center text-muted">Aucun contrat trouvé.</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</t:layout>
