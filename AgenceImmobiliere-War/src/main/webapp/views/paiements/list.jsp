<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<t:layout title="Historique des Paiements">
    <div class="mb-3">
        <a href="${pageContext.request.contextPath}/servlet/paiements?action=new" class="btn btn-primary">
            <i class="bi bi-cash-stack me-1"></i> Encaisser un Loyer
        </a>
    </div>

    <div class="card shadow-sm">
        <div class="card-body">
            <table class="table table-hover">
                <thead class="table-light">
                    <tr>
                        <th>Quittance</th>
                        <th>Date</th>
                        <th>Mois</th>
                        <th>Locataire</th>
                        <th>Montant</th>
                        <th>Mode</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="p" items="${paiements}">
                        <tr>
                            <td><code>${p.numeroQuittance}</code></td>
                            <td>${p.datePaiement}</td>
                            <td>${p.moisConcerne}</td>
                            <td>${p.contrat.locataire.nom}</td>
                            <td><strong>${p.montantPaye} CFA</strong></td>
                            <td><span class="badge bg-light text-dark border">${p.mode}</span></td>
                            <td>
                                <a href="${pageContext.request.contextPath}/servlet/paiements?action=quittance&id=${p.id}" class="btn btn-sm btn-outline-danger">
                                    <i class="bi bi-file-pdf"></i>
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty paiements}">
                        <tr>
                            <td colspan="7" class="text-center text-muted">Aucun paiement enregistré.</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</t:layout>
