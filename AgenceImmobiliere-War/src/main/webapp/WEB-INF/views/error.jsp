<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Erreur — Agence Immobilière</title>
    <style>
        body { font-family: 'Segoe UI', sans-serif; background: #F1EFE8; display: flex;
               align-items: center; justify-content: center; min-height: 100vh; margin: 0; }
        .box { background: #fff; border-radius: 12px; padding: 2.5rem; max-width: 600px;
               width: 100%; box-shadow: 0 4px 24px rgba(0,0,0,.10); }
        h1  { color: #E24B4A; font-size: 1.4rem; margin-bottom: .5rem; }
        .code { font-size: 2.5rem; font-weight: 900; color: #E24B4A; }
        pre { background: #2C2C2A; color: #e2e8f0; border-radius: 8px;
              padding: 1rem; font-size: 12px; overflow-x: auto; white-space: pre-wrap;
              max-height: 400px; overflow-y: auto; margin-top: 1rem; }
        a   { display: inline-block; margin-top: 1.5rem; padding: .6rem 1.2rem;
              background: #0F6E56; color: #fff; border-radius: 6px;
              text-decoration: none; font-weight: 600; }
        a:hover { background: #085041; }
        .meta { color: #888; font-size: 13px; margin-top: .5rem; }
    </style>
</head>
<body>
<div class="box">
    <div class="code">
        <%= pageContext.getErrorData().getStatusCode() == 0
            ? "ERR" : pageContext.getErrorData().getStatusCode() %>
    </div>
    <h1>Une erreur est survenue</h1>
    <p class="meta">
        Servlet : <%= pageContext.getErrorData().getServletName() %> |
        URI : <%= pageContext.getErrorData().getRequestURI() %>
    </p>

    <% if (pageContext.getErrorData().getThrowable() != null) { %>
    <pre><% pageContext.getErrorData().getThrowable().printStackTrace(new java.io.PrintWriter(out)); %></pre>
    <% } %>

    <a href="${pageContext.request.contextPath}/login">← Retour connexion</a>
    &nbsp;
    <a href="${pageContext.request.contextPath}/dashboard" style="background:#378ADD">Tableau de bord</a>
</div>
</body>
</html>
