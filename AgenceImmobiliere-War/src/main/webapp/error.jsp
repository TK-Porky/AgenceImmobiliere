<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
         isErrorPage="true" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<t:layout title="Erreur">
    <div style="text-align:center; padding: 4rem 2rem;">
        <div style="font-size:64px; margin-bottom:1rem;">⚠️</div>
        <h2 style="font-size:22px; margin-bottom:.5rem;">Une erreur est survenue</h2>
        <p style="color:var(--gray-400); font-size:14px; margin-bottom:2rem;">
            Code : ${pageContext.errorData.statusCode} —
            ${pageContext.errorData.throwable.message}
        </p>
        <a href="${pageContext.request.contextPath}/dashboard"
           class="btn btn-primary">← Retour au tableau de bord</a>
    </div>
</t:layout>