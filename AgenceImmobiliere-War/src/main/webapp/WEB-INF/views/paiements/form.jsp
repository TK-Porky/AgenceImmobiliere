<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<t:layout title="Enregistrer un paiement" activeMenu="paiements">

    <div class="page-header">
        <div>
            <h2><i data-lucide='banknote'></i> Enregistrer un paiement de loyer</h2>
            <p>Saisissez les informations du règlement</p>
        </div>
        <a href="${pageContext.request.contextPath}/servlet/paiements" class="btn btn-ghost">← Retour</a>
    </div>

    <c:if test="${not empty error}">
        <div class="alert alert-danger"><i data-lucide="x-circle"></i> ${error}</div>
    </c:if>

    <div class="card">
        <div class="card-header"><i data-lucide="credit-card"></i><h3>Nouveau paiement</h3></div>
        <div class="card-body">
            <form method="post" action="${pageContext.request.contextPath}/servlet/paiements">

                <div class="form-grid form-grid-2" style="margin-bottom:1rem;">
                    <div class="form-group">
                        <label>Contrat de bail *</label>
                        <select name="contratId" required id="contratSelect"
                                onchange="updateLoyer(this)">
                            <option value="">-- Choisir un contrat actif --</option>
                            <c:forEach var="c" items="${contratsActifs}">
                                <option value="${c.id}"
                                        data-loyer="${c.loyerMensuelFcfa}"
                                    ${param.contratId == c.id ? 'selected' : ''}>
                                    #${c.id} — ${c.locataire.nom} ${c.locataire.prenom}
                                    | [${c.bien.reference}] ${c.bien.adresse}
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Mois concerné *</label>
                        <input type="month" name="moisConcerne"
                               value="${empty param.moisConcerne
                                        ? pageContext.response.getWriter()
                                        : param.moisConcerne}"
                               required/>
                        <span class="form-hint">Format : AAAA-MM (ex: 2024-12)</span>
                    </div>
                </div>

                <div class="form-grid form-grid-3" style="margin-bottom:1rem;">
                    <div class="form-group">
                        <label>Montant payé (FCFA) *</label>
                        <input type="number" step="0.01" name="montantPaye"
                               id="montantPaye"
                               value="${empty param.montantPaye ? '' : param.montantPaye}"
                               placeholder="Ex: 150000" required/>
                        <span class="form-hint" id="loyerHint">
                            Loyer contractuel : sélectionnez un contrat
                        </span>
                    </div>
                    <div class="form-group">
                        <label>Mode de paiement *</label>
                        <select name="mode" required>
                            <option value="">-- Mode --</option>
                            <option value="ESPECES"      ${param.mode=='ESPECES'     ?'selected':''}>Espèces</option>
                            <option value="VIREMENT"     ${param.mode=='VIREMENT'    ?'selected':''}>Virement bancaire</option>
                            <option value="MOBILE_MONEY" ${param.mode=='MOBILE_MONEY'?'selected':''}>Mobile Money (MTN/Orange)</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Pénalité de retard (FCFA)</label>
                        <input type="number" step="0.01" name="penaliteRetard"
                               value="${empty param.penaliteRetard ? '0' : param.penaliteRetard}"
                               placeholder="0"/>
                        <span class="form-hint">0 si paiement dans les délais</span>
                    </div>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn-primary"><i data-lucide="check-circle-2"></i> Enregistrer le paiement</button>
                    <a href="${pageContext.request.contextPath}/servlet/paiements"
                       class="btn btn-ghost">Annuler</a>
                </div>
            </form>
        </div>
    </div>

    <script>
        function updateLoyer(sel) {
            const opt    = sel.options[sel.selectedIndex];
            const loyer  = opt.dataset.loyer;
            const hint   = document.getElementById('loyerHint');
            const input  = document.getElementById('montantPaye');
            if (loyer) {
                hint.textContent = 'Loyer contractuel : ' +
                    Number(loyer).toLocaleString('fr-FR') + ' FCFA';
                input.value = loyer;
            } else {
                hint.textContent = 'Loyer contractuel : sélectionnez un contrat';
            }
        }
        // Déclencher au chargement si pré-sélectionné
        window.addEventListener('DOMContentLoaded', () => {
            const sel = document.getElementById('contratSelect');
            if (sel.value) updateLoyer(sel);
        });
    </script>

</t:layout>