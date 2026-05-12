<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<t:layout title="Liste des Propriétaires">
    <div class="mb-3">
        <a href="${pageContext.request.contextPath}/servlet/proprietaires?action=edit" class="btn btn-primary">
            <i class="bi bi-plus-circle me-1"></i> Nouveau Propriétaire
        </a>
    </div>

    <div class="card shadow-sm">
        <div class="card-body">
            <table class="table table-hover">
                <thead class="table-light">
                    <tr>
                        <th>ID</th>
                        <th>Nom & Prénom</th>
                        <th>Téléphone</th>
                        <th>Email</th>
                        <th>N° Pièce</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="p" items="${proprietaires}">
                        <tr>
                            <td>${p.id}</td>
                            <td>${p.nom} ${p.prenom}</td>
                            <td>${p.telephone}</td>
                            <td>${p.email}</td>
                            <td>${p.numPiece}</td>
                            <td>
                                <a href="${pageContext.request.contextPath}/servlet/proprietaires?action=edit&id=${p.id}" class="btn btn-sm btn-outline-warning">
                                    <i class="bi bi-pencil"></i>
                                </a>
                                <a href="${pageContext.request.contextPath}/servlet/proprietaires?action=detail&id=${p.id}" class="btn btn-sm btn-outline-info">
                                    <i class="bi bi-eye"></i>
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty proprietaires}">
                        <tr>
                            <td colspan="6" class="text-center text-muted">Aucun propriétaire trouvé.</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</t:layout>
