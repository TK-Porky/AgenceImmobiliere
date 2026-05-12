<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<t:layout title="Liste des Locataires">
    <div class="mb-3">
        <a href="${pageContext.request.contextPath}/servlet/locataires?action=edit" class="btn btn-primary">
            <i class="bi bi-person-plus me-1"></i> Nouveau Locataire
        </a>
    </div>

    <div class="card shadow-sm">
        <div class="card-body">
            <table class="table table-hover">
                <thead class="table-light">
                    <tr>
                        <th>Nom & Prénom</th>
                        <th>Téléphone</th>
                        <th>Profession</th>
                        <th>Caution Versée</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="l" items="${locataires}">
                        <tr>
                            <td>${l.nom} ${l.prenom}</td>
                            <td>${l.telephone}</td>
                            <td>${l.profession}</td>
                            <td>${l.cautionVersee} CFA</td>
                            <td>
                                <a href="${pageContext.request.contextPath}/servlet/locataires?action=edit&id=${l.id}" class="btn btn-sm btn-outline-warning">
                                    <i class="bi bi-pencil"></i>
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty locataires}">
                        <tr>
                            <td colspan="5" class="text-center text-muted">Aucun locataire trouvé.</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</t:layout>
