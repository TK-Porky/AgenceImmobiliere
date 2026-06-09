<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Connexion — Agence Immobilière</title>
    <style>
        *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }
        :root {
            --primary:      #0F6E56;
            --primary-dark: #085041;
            --primary-light:#E1F5EE;
            --accent:       #EF9F27;
            --gray-100:     #F1EFE8;
            --gray-200:     #D3D1C7;
            --gray-400:     #888780;
            --gray-800:     #2C2C2A;
            --danger:       #E24B4A;
            --danger-light: #FCEBEB;
            --white:        #FFFFFF;
        }
        body {
            font-family: 'Segoe UI', system-ui, sans-serif;
            background: var(--primary-dark);
            min-height: 100vh;
            display: flex; align-items: center; justify-content: center;
        }
        .login-card {
            background: var(--white);
            border-radius: 16px;
            padding: 2.5rem;
            width: 100%; max-width: 380px;
            box-shadow: 0 20px 60px rgba(0,0,0,.25);
        }
        .login-logo {
            text-align: center; margin-bottom: 2rem;
        }
        .login-logo .icon {
            width: 56px; height: 56px;
            background: var(--primary-light);
            border-radius: 14px;
            display: inline-flex; align-items: center; justify-content: center;
            font-size: 28px; margin-bottom: .75rem;
        }
        .login-logo h1 {
            font-size: 18px; font-weight: 800; color: var(--gray-800);
        }
        .login-logo p {
            font-size: 12px; color: var(--gray-400); margin-top: 2px;
        }
        label {
            display: block; font-size: 11px; font-weight: 700;
            text-transform: uppercase; letter-spacing: .4px;
            color: var(--gray-400); margin-bottom: .35rem;
        }
        input[type="text"], input[type="password"] {
            width: 100%; padding: .6rem .85rem;
            border: 1.5px solid var(--gray-200);
            border-radius: 8px; font-size: 14px;
            color: var(--gray-800); outline: none; transition: border-color .15s;
            margin-bottom: 1rem;
        }
        input:focus { border-color: var(--primary); box-shadow: 0 0 0 3px rgba(15,110,86,.1); }
        .btn-login {
            width: 100%; padding: .7rem;
            background: var(--primary); color: #fff;
            border: none; border-radius: 8px; font-size: 14px;
            font-weight: 700; cursor: pointer; transition: background .15s;
        }
        .btn-login:hover { background: var(--primary-dark); }
        .alert-danger {
            background: var(--danger-light); color: var(--danger);
            padding: .6rem .85rem; border-radius: 8px;
            font-size: 13px; margin-bottom: 1rem;
            border-left: 3px solid var(--danger);
        }
        .login-footer {
            text-align: center; margin-top: 1.5rem;
            font-size: 11px; color: var(--gray-400);
        }
    </style>
</head>
<body>
    <div class="login-card">
        <div class="login-logo">
            <div class="icon"><i data-lucide="building-2"></i></div>
            <h1>Agence Immobilière</h1>
            <p>Groupe 14 - Jakarta EE / WildFly</p>
        </div>

        <c:if test="${not empty error}">
            <div class="alert-danger"><i data-lucide="x-circle"></i> ${error}</div>
        </c:if>
        
        <c:if test="${not empty success}">
            <div style="background:#EAF3DE;color:#3B6D11;padding:.6rem .85rem;border-radius:8px;font-size:13px;margin-bottom:1rem;border-left:3px solid #3B6D11;">
                <i data-lucide="check-circle-2"></i> ${success}
            </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <div>
                <label>Identifiant</label>
                <input type="text" name="login"
                       value="${param.login}"
                       placeholder="Ex: admin"
                       autocomplete="username" required/>
            </div>
            <div>
                <label>Mot de passe</label>
                <input type="password" name="password"
                       placeholder="••••••••"
                       autocomplete="current-password" required/>
            </div>
            <button type="submit" class="btn-login">Se connecter →</button>
        </form>

        <div class="login-footer">Licence 3 · Groupes de 14 · 2024–2025</div>
    </div>
</body>
</html>