<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<t:layout title="Notifications SMS">

    <div class="page-header">
        <div>
            <h2><i data-lucide="message-square"></i> Notifications SMS</h2>
            <p>Envoyez des alertes et relances à vos locataires</p>
        </div>
        <span class="badge ${modemActif ? 'badge-success' : 'badge-danger'}">
            API : ${modemActif ? 'Connecté' : 'Hors ligne'}
        </span>
    </div>

    <%-- Résultat d'une action --%>
    <c:if test="${not empty smsResultat}">
        <div class="alert alert-success">
            <i data-lucide="info"></i> ${smsResultat}
        </div>
    </c:if>

    <%-- Envois groupés --%>
    <div class="stats-grid" style="grid-template-columns: 1fr 1fr;">
        <div class="card">
            <div class="card-header">
                <i data-lucide="banknote" class="text-warning"></i>
                <h3>Relances Loyers Impayés</h3>
            </div>
            <div class="card-body">
                <p style="font-size: 13px; color: var(--gray-600); margin-bottom: 1rem;">
                    Envoie une relance SMS à tous les locataires dont le loyer du mois
                    courant n'est pas encore enregistré et dont l'échéance est dépassée.
                </p>
                <p class="form-hint" style="background: var(--gray-50); padding: 8px; border-radius: 4px;">
                    Message : <em>Loyer de [mois] pour [bien] non recu. Echeance depassee depuis [N] jours</em>
                </p>
                
                <form method="post" action="${pageContext.request.contextPath}/sms" style="margin-top: 1.5rem;">
                    <input type="hidden" name="action" value="relances_loyers"/>
                    <button type="submit" class="btn btn-primary" style="width: 100%; justify-content: center;"
                            ${not modemActif ? 'disabled' : ''}>
                        <i data-lucide="send"></i> Envoyer les relances
                    </button>
                </form>
            </div>
        </div>

        <div class="card">
            <div class="card-header">
                <i data-lucide="calendar-days" class="text-accent"></i>
                <h3>Alertes Expiration de Bail</h3>
            </div>
            <div class="card-body">
                <p style="font-size: 13px; color: var(--gray-600); margin-bottom: 1rem;">
                    Envoie une alerte SMS à tous les locataires dont le bail expire
                    dans les 30 prochains jours.
                </p>
                <p class="form-hint" style="background: var(--gray-50); padding: 8px; border-radius: 4px;">
                    Message : <em>Le bail de [locataire] pour le [bien] expire dans [N] Jours.</em>
                </p>

                <form method="post" action="${pageContext.request.contextPath}/sms" style="margin-top: 1.5rem;">
                    <input type="hidden" name="action" value="alertes_baux"/>
                    <button type="submit" class="btn btn-danger" style="width: 100%; justify-content: center;"
                            ${not modemActif ? 'disabled' : ''}>
                        <i data-lucide="send"></i> Envoyer les alertes
                    </button>
                </form>
            </div>
        </div>
    </div>

    <%-- Envoi Unitaire --%>
    <div class="card" style="margin-top: 1.5rem;">
        <div class="card-header">
            <i data-lucide="message-square" class="text-primary"></i>
            <h3>Envoi de SMS individuel</h3>
        </div>
        <div class="card-body">
            <form method="post" action="${pageContext.request.contextPath}/sms" class="form-grid form-grid-3">
                <input type="hidden" name="action" value="sms_libre"/>
                
                <div class="form-group">
                    <label>Destinataire</label>
                    <select name="telephone" required>
                        <option value="">-- Choisir un locataire --</option>
                        <c:forEach var="l" items="${locataires}">
                            <option value="${l.telephone}">${l.nom} ${l.prenom} (${l.telephone})</option>
                        </c:forEach>
                    </select>
                </div>

                <div class="form-group" style="grid-column: span 2;">
                    <label>Message</label>
                    <input type="text" name="message" placeholder="Votre message ici..." required/>
                </div>

                <div class="form-actions" style="grid-column: span 3; border: none; padding: 0; margin: 0;">
                    <button type="submit" class="btn btn-primary" ${not modemActif ? 'disabled' : ''}>
                        <i data-lucide="send"></i> Envoyer le message
                    </button>
                </div>
            </form>
        </div>
    </div>

    <%-- Avertissement modem hors-ligne --%>
    <c:if test="${not modemActif}">
        <div class="alert alert-warning mt-4">
            <i class="bi bi-exclamation-triangle"></i>
            <strong>La clé API Africa's Talking n'est pas configurée.</strong><br/>
            Pour corriger cela :
            <ul>
                <li>Créez un fichier <code>src/main/resources/config.properties</code> à partir de l'exemple.</li>
                <li>OU Ajoutez <code>-Dsms.at.username=sandbox</code> et <code>-Dsms.at.apikey=VOTRE_CLE</code> dans les options JVM.</li>
            </ul>
        </div>
    </c:if>

</t:layout>
