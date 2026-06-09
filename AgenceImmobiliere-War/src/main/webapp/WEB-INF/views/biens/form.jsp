<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<t:layout title="${empty bien.id ? 'Nouveau bien' : 'Modifier bien'}" activeMenu="biens">

    <div class="page-header">
        <div>
            <h2>${empty bien.id ? 'Nouveau bien immobilier' : 'Modifier le bien — '.concat(bien.reference)}</h2>
            <p>Renseignez les informations du bien</p>
        </div>
        <a href="${pageContext.request.contextPath}/servlet/biens" class="btn btn-ghost">← Retour</a>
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
            <h3>Informations du bien</h3>
        </div>
        <div class="card-body">
            <form method="post"
                  action="${pageContext.request.contextPath}/servlet/biens"
                  enctype="multipart/form-data">

                <input type="hidden" name="action" value="${empty bien.id ? 'create' : 'update'}"/>
                <input type="hidden" name="id"     value="${bien.id}"/>

                <div class="form-grid form-grid-3" style="margin-bottom:1rem;">
                    <div class="form-group">
                        <label>Référence</label>
                        <input type="text" name="reference" value="${bien.reference}"
                               placeholder="Auto-généré (ex: IMM-0042)"
                               ${empty bien.id ? 'readonly style=background:var(--gray-50)' : ''}/>
                        <span class="form-hint">Généré automatiquement à la création</span>
                    </div>
                    <div class="form-group">
                        <label>Type de bien *</label>
                        <select name="typeBien" required>
                            <option value="">-- Choisir --</option>
                            <option value="APPARTEMENT" ${bien.typeBien=='APPARTEMENT'?'selected':''}>Appartement</option>
                            <option value="VILLA"       ${bien.typeBien=='VILLA'      ?'selected':''}>Villa</option>
                            <option value="STUDIO"      ${bien.typeBien=='STUDIO'     ?'selected':''}>Studio</option>
                            <option value="BUREAU"      ${bien.typeBien=='BUREAU'     ?'selected':''}>Bureau</option>
                            <option value="MAGASIN"     ${bien.typeBien=='MAGASIN'    ?'selected':''}>Magasin</option>
                            <option value="TERRAIN"     ${bien.typeBien=='TERRAIN'    ?'selected':''}>Terrain</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Superficie (m²)</label>
                        <input type="number" step="0.01" name="superficieM2"
                               value="${bien.superficieM2}" placeholder="Ex: 75.5"/>
                    </div>
                </div>

                <div class="form-grid form-grid-2" style="margin-bottom:1rem;">
                    <div class="form-group">
                        <label>Adresse *</label>
                        <input type="text" name="adresse" value="${bien.adresse}"
                               placeholder="Ex: Rue de la Paix, Bastos" required/>
                    </div>
                    <div class="form-group">
                        <label>Quartier</label>
                        <input type="text" name="quartier" value="${bien.quartier}"
                               placeholder="Ex: Bastos, Melen, Nlongkak..."/>
                    </div>
                </div>

                <div class="form-grid form-grid-3" style="margin-bottom:1rem;">
                    <div class="form-group">
                        <label>Loyer mensuel (FCFA) *</label>
                        <input type="number" step="0.01" name="loyerMensuelFcfa"
                               value="${bien.loyerMensuelFcfa}"
                               placeholder="Ex: 150000" required/>
                    </div>
                    <div class="form-group">
                        <label>Propriétaire *</label>
                        <select name="proprietaireId" required>
                            <option value="">-- Choisir --</option>
                            <c:forEach var="p" items="${proprietaires}">
                                <option value="${p.id}"
                                    ${bien.proprietaire.id == p.id ? 'selected' : ''}>
                                    ${p.nom} ${p.prenom}
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Statut</label>
                        <select name="statut">
                            <option value="DISPONIBLE" ${bien.statut=='DISPONIBLE'?'selected':''}>Disponible</option>
                            <option value="LOUE"       ${bien.statut=='LOUE'      ?'selected':''}>Loué</option>
                            <option value="A_VENDRE"   ${bien.statut=='A_VENDRE'  ?'selected':''}>À vendre</option>
                            <option value="EN_TRAVAUX" ${bien.statut=='EN_TRAVAUX'?'selected':''}>En travaux</option>
                        </select>
                    </div>
                </div>

                <div class="form-grid form-grid-2" style="margin-bottom:1rem;">
                    <div class="form-group">
                        <label>Description / Équipements</label>
                        <textarea name="description"
                                  placeholder="Climatisée, gardiennage, parking, piscine...">${bien.description}</textarea>
                    </div>
                    <div class="form-group">
                        <label>Photo principale</label>
                        <input type="file" name="photo" accept="image/*"/>
                        <span class="form-hint">JPG, PNG — max 2 Mo</span>
                        <c:if test="${not empty bien.photoFilename}">
                            <p style="margin-top:.4rem; font-size:12px;">
                                Photo actuelle : <code>${bien.photoFilename}</code>
                            </p>
                        </c:if>
                    </div>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">
                        ${empty bien.id ? 'Enregistrer' : 'Mettre à jour'}
                    </button>
                    <a href="${pageContext.request.contextPath}/servlet/biens"
                       class="btn btn-ghost">Annuler</a>
                </div>
            </form>
        </div>
    </div>

</t:layout>