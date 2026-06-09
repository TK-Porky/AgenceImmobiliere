<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<t:layout title="${empty proprietaire.id ? 'Nouveau propriétaire' : 'Modifier propriétaire'}"
          activeMenu="proprietaires">

    <div class="page-header">
        <div>
            <h2>${empty proprietaire.id ? 'Nouveau propriétaire' : 'Modifier — '.concat(proprietaire.nom)}</h2>
            <p>Renseignez les coordonnées du propriétaire</p>
        </div>
        <a href="${pageContext.request.contextPath}/servlet/proprietaires"
           class="btn btn-ghost">← Retour</a>
    </div>

    <c:if test="${not empty errors}">
        <div class="alert alert-danger">
            <i data-lucide='x-circle'></i> <strong>Erreurs de validation :</strong>
            <ul style="margin:.4rem 0 0 1.2rem;">
                <c:forEach var="err" items="${errors}">
                    <li>${err}</li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <div class="card">
        <div class="card-header">
            <i data-lucide="clipboard-list"></i>
            <h3>Informations du propriétaire</h3>
        </div>
        <div class="card-body">
            <form method="post"
                  action="${pageContext.request.contextPath}/servlet/proprietaires">

                <input type="hidden" name="action"
                       value="${empty proprietaire.id ? 'create' : 'update'}"/>
                <input type="hidden" name="id" value="${proprietaire.id}"/>

                <div class="form-grid form-grid-2" style="margin-bottom:1rem;">
                    <div class="form-group">
                        <label>Nom *</label>
                        <input type="text" name="nom"
                               value="${proprietaire.nom}"
                               placeholder="Ex: ATANGANA"
                               required/>
                    </div>
                    <div class="form-group">
                        <label>Prénom *</label>
                        <input type="text" name="prenom"
                               value="${proprietaire.prenom}"
                               placeholder="Ex: Paul"
                               required/>
                    </div>
                </div>

                <div class="form-grid form-grid-2" style="margin-bottom:1rem;">
                    <div class="form-group">
                        <label>Téléphone *</label>
                        <input type="tel" name="telephone"
                               value="${proprietaire.telephone}"
                               placeholder="Ex: 6XXXXXXXX"
                               required/>
                        <span class="form-hint">Numéro camerounais (MTN / Orange)</span>
                    </div>
                    <div class="form-group">
                        <label>Email</label>
                        <input type="email" name="email"
                               value="${proprietaire.email}"
                               placeholder="Ex: paul@email.com"/>
                        <span class="form-hint">Optionnel — doit être unique</span>
                    </div>
                </div>

                <div class="form-grid form-grid-2" style="margin-bottom:1rem;">
                    <div class="form-group">
                        <label>Numéro de pièce *</label>
                        <input type="text" name="numPiece"
                               value="${proprietaire.numPiece}"
                               placeholder="Ex: CNI-123456789"
                               required/>
                        <span class="form-hint">CNI ou passeport</span>
                    </div>
                    <div class="form-group">
                        <label>Adresse</label>
                        <textarea name="adresse"
                                  placeholder="Ex: Rue Nkolo, Bastos, Yaoundé"
                                  rows="2">${proprietaire.adresse}</textarea>
                    </div>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">
                        ${empty proprietaire.id ? 'Enregistrer' : 'Mettre à jour'}
                    </button>
                    <a href="${pageContext.request.contextPath}/servlet/proprietaires"
                       class="btn btn-ghost">Annuler</a>
                </div>

            </form>
        </div>
    </div>

</t:layout>