<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<t:layout title="${proprietaire.id == null ? 'Ajouter' : 'Modifier'} un Propriétaire">
    <div class="card shadow-sm mx-auto" style="max-width: 800px;">
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/servlet/proprietaires" method="post">
                <input type="hidden" name="id" value="${proprietaire.id}">
                
                <div class="row mb-3">
                    <div class="col-md-6">
                        <label class="form-label">Nom</label>
                        <input type="text" name="nom" class="form-control" value="${proprietaire.nom}" required>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label">Prénom</label>
                        <input type="text" name="prenom" class="form-control" value="${proprietaire.prenom}" required>
                    </div>
                </div>

                <div class="row mb-3">
                    <div class="col-md-6">
                        <label class="form-label">Email</label>
                        <input type="email" name="email" class="form-control" value="${proprietaire.email}">
                    </div>
                    <div class="col-md-6">
                        <label class="form-label">Téléphone</label>
                        <input type="text" name="telephone" class="form-control" value="${proprietaire.telephone}" required>
                    </div>
                </div>

                <div class="mb-3">
                    <label class="form-label">Numéro de Pièce (CNI/Passport)</label>
                    <input type="text" name="numPiece" class="form-control" value="${proprietaire.numPiece}" required>
                </div>

                <div class="mb-3">
                    <label class="form-label">Adresse</label>
                    <textarea name="adresse" class="form-control" rows="2">${proprietaire.adresse}</textarea>
                </div>

                <div class="d-flex justify-content-end gap-2">
                    <a href="${pageContext.request.contextPath}/servlet/proprietaires" class="btn btn-secondary">Annuler</a>
                    <button type="submit" class="btn btn-success">
                        ${proprietaire.id == null ? 'Enregistrer' : 'Mettre à jour'}
                    </button>
                </div>
            </form>
        </div>
    </div>
</t:layout>
