<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<t:layout title="${empty locataire.id ? 'Nouveau locataire' : 'Modifier locataire'}"
          activeMenu="locataires">

    <div class="page-header">
        <div>
            <h2>${empty locataire.id ? 'Nouveau locataire' : 'Modifier — '.concat(locataire.nom)}</h2>
            <p>Renseignez les informations du locataire</p>
        </div>
        <a href="${pageContext.request.contextPath}/servlet/locataires"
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
            <h3>Informations du locataire</h3>
        </div>
        <div class="card-body">
            <form method="post"
                  action="${pageContext.request.contextPath}/servlet/locataires">

                <input type="hidden" name="action"
                       value="${empty locataire.id ? 'create' : 'update'}"/>
                <input type="hidden" name="id" value="${locataire.id}"/>

                <%-- Identité --%>
                <div class="form-grid form-grid-2" style="margin-bottom:1rem;">
                    <div class="form-group">
                        <label>Nom *</label>
                        <input type="text" name="nom"
                               value="${locataire.nom}"
                               placeholder="Ex: MBARGA"
                               required/>
                    </div>
                    <div class="form-group">
                        <label>Prénom *</label>
                        <input type="text" name="prenom"
                               value="${locataire.prenom}"
                               placeholder="Ex: Cécile"
                               required/>
                    </div>
                </div>

                <%-- Contact --%>
                <div class="form-grid form-grid-2" style="margin-bottom:1rem;">
                    <div class="form-group">
                        <label>Téléphone *</label>
                        <input type="tel" name="telephone"
                               value="${locataire.telephone}"
                               placeholder="Ex: 6XXXXXXXX"
                               required/>
                        <span class="form-hint">Utilisé pour les SMS de relance loyer</span>
                    </div>
                    <div class="form-group">
                        <label>Email</label>
                        <input type="email" name="email"
                               value="${locataire.email}"
                               placeholder="Ex: cecile@email.com"/>
                    </div>
                </div>

                <%-- Pièce & Profession --%>
                <div class="form-grid form-grid-2" style="margin-bottom:1rem;">
                    <div class="form-group">
                        <label>Numéro de pièce *</label>
                        <input type="text" name="numPiece"
                               value="${locataire.numPiece}"
                               placeholder="Ex: CNI-987654321"
                               required/>
                        <span class="form-hint">CNI ou passeport</span>
                    </div>
                    <div class="form-group">
                        <label>Profession</label>
                        <input type="text" name="profession"
                               value="${locataire.profession}"
                               placeholder="Ex: Enseignant, Commerçant..."/>
                    </div>
                </div>

                <%-- Caution --%>
                <div class="form-grid" style="margin-bottom:1rem;">
                    <div class="form-group" style="max-width:280px;">
                        <label>Caution versée (FCFA)</label>
                        <input type="number" step="0.01" name="cautionVersee"
                               value="${empty locataire.cautionVersee
                                        ? '0' : locataire.cautionVersee}"
                               placeholder="Ex: 300000"/>
                        <span class="form-hint">
                            Montant de la caution réglée à l'entrée dans les lieux
                        </span>
                    </div>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">
                        ${empty locataire.id ? 'Enregistrer' : 'Mettre à jour'}
                    </button>
                    <a href="${pageContext.request.contextPath}/servlet/locataires"
                       class="btn btn-ghost">Annuler</a>
                </div>

            </form>
        </div>
    </div>

</t:layout>