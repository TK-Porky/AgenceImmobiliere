<%@ tag description="Layout principal" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ attribute name="title" required="true" %>
<%@ attribute name="activeMenu" required="false" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>${title} — Agence Immobilière</title>

    <!-- Lucide Icons -->
    <script src="https://unpkg.com/lucide@0.417.0/dist/umd/lucide.min.js"></script>
    <style>
        /* ===== LUCIDE ICONS ===== */
        i[data-lucide] {
            display: inline-flex;
            width:  16px;
            height: 16px;
            stroke-width: 2;
            vertical-align: middle;
            flex-shrink: 0;
        }
        .nav-link i[data-lucide]       { width: 18px; height: 18px; }
        .icon-wrap i[data-lucide]      { width: 20px; height: 20px; stroke: #fff; }
        .login-logo .icon i[data-lucide] { width: 28px; height: 28px; color: var(--primary); }
        .card-header i[data-lucide]    { width: 18px; height: 18px; color: var(--primary); }
        h2 i[data-lucide]              { width: 22px; height: 22px; color: var(--primary); margin-right: 4px; }
        .alert i[data-lucide]          { width: 16px; height: 16px; flex-shrink: 0; }
        .alert-danger  i[data-lucide]  { color: var(--danger); }
        .alert-success i[data-lucide]  { color: var(--success); }
        .btn i[data-lucide]            { width: 14px; height: 14px; }
        .text-warning { color: var(--accent); }
        .text-accent  { color: var(--accent); }
        .empty-state i[data-lucide]    { width: 40px; height: 40px; color: var(--gray-200); }
    </style>
    <style>
        /* ===== RESET & VARIABLES ===== */
        *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }

        :root {
            --primary:      #0F6E56;
            --primary-dark: #085041;
            --primary-light:#E1F5EE;
            --accent:       #EF9F27;
            --accent-light: #FAEEDA;
            --danger:       #E24B4A;
            --danger-light: #FCEBEB;
            --success:      #3B6D11;
            --success-light:#EAF3DE;
            --gray-50:      #F8F9FA;
            --gray-100:     #F1EFE8;
            --gray-200:     #D3D1C7;
            --gray-400:     #888780;
            --gray-600:     #5F5E5A;
            --gray-800:     #2C2C2A;
            --white:        #FFFFFF;
            --nav-w:        240px;
            --topbar-h:     56px;
            --radius-sm:    6px;
            --radius-md:    10px;
            --radius-lg:    14px;
            --shadow-sm:    0 1px 3px rgba(0,0,0,.08);
            --shadow-md:    0 4px 12px rgba(0,0,0,.10);
            --font:         'Segoe UI', system-ui, sans-serif;
        }

        body {
            font-family: var(--font);
            background: var(--gray-100);
            color: var(--gray-800);
            display: flex;
            min-height: 100vh;
        }

        /* ===== SIDEBAR ===== */
        .sidebar {
            width: var(--nav-w);
            background: var(--primary-dark);
            color: #fff;
            display: flex;
            flex-direction: column;
            position: fixed;
            top: 0; left: 0;
            height: 100vh;
            z-index: 100;
            overflow-y: auto;
        }
        .sidebar-brand {
            padding: 1.25rem 1.5rem;
            border-bottom: 1px solid rgba(255,255,255,.12);
            display: flex; align-items: center; gap: 10px;
        }
        .sidebar-brand .icon-wrap {
            width: 34px; height: 34px;
            background: var(--accent);
            border-radius: var(--radius-sm);
            display: flex; align-items: center; justify-content: center;
        }
        .sidebar-brand .icon-wrap span { font-size: 18px; }
        .sidebar-brand h1 {
            font-size: 14px; font-weight: 700;
            color: #fff; letter-spacing: .3px; line-height: 1.3;
        }
        .sidebar-brand p { font-size: 11px; color: rgba(255,255,255,.55); }

        .nav-section { padding: .75rem 0; }
        .nav-section-label {
            font-size: 10px; font-weight: 700; text-transform: uppercase;
            letter-spacing: 1px; color: rgba(255,255,255,.4);
            padding: .5rem 1.5rem .25rem;
        }
        .nav-link {
            display: flex; align-items: center; gap: 10px;
            padding: .55rem 1.5rem; font-size: 13.5px; color: rgba(255,255,255,.75);
            text-decoration: none; border-radius: 0; transition: all .15s;
            border-left: 3px solid transparent;
        }
        .nav-link:hover   { background: rgba(255,255,255,.08); color: #fff; }
        .nav-link.active  {
            background: rgba(255,255,255,.13); color: #fff;
            border-left-color: var(--accent);
        }
        .nav-link .icon { font-size: 16px; width: 18px; text-align: center; }

        .sidebar-footer {
            margin-top: auto;
            padding: 1rem 1.5rem;
            border-top: 1px solid rgba(255,255,255,.12);
            font-size: 12px; color: rgba(255,255,255,.45);
        }

        /* ===== TOPBAR ===== */
        .topbar {
            position: fixed;
            top: 0; left: var(--nav-w); right: 0;
            height: var(--topbar-h);
            background: var(--white);
            border-bottom: 1px solid var(--gray-200);
            display: flex; align-items: center;
            padding: 0 1.5rem;
            z-index: 90;
            gap: 1rem;
        }
        .topbar-breadcrumb { font-size: 13px; color: var(--gray-400); flex: 1; }
        .topbar-breadcrumb strong { color: var(--gray-800); }
        .topbar-user {
            display: flex; align-items: center; gap: 8px;
            font-size: 13px; font-weight: 600; color: var(--gray-800);
        }
        .avatar {
            width: 30px; height: 30px; border-radius: 50%;
            background: var(--primary-light);
            color: var(--primary);
            display: flex; align-items: center; justify-content: center;
            font-size: 12px; font-weight: 700;
        }

        /* ===== MAIN CONTENT ===== */
        .main-content {
            margin-left: var(--nav-w);
            margin-top: var(--topbar-h);
            padding: 1.75rem;
            flex: 1;
            min-height: calc(100vh - var(--topbar-h));
        }

        /* ===== PAGE HEADER ===== */
        .page-header {
            display: flex; align-items: center; justify-content: space-between;
            margin-bottom: 1.5rem;
        }
        .page-header h2 { font-size: 20px; font-weight: 700; }
        .page-header p  { font-size: 13px; color: var(--gray-400); margin-top: 2px; }

        /* ===== BOUTONS ===== */
        .btn {
            display: inline-flex; align-items: center; gap: 6px;
            padding: .45rem 1rem; font-size: 13px; font-weight: 600;
            border-radius: var(--radius-sm); border: none; cursor: pointer;
            text-decoration: none; transition: all .15s;
        }
        .btn-primary   { background: var(--primary); color: #fff; }
        .btn-primary:hover { background: var(--primary-dark); }
        .btn-danger    { background: var(--danger); color: #fff; }
        .btn-danger:hover { opacity: .85; }
        .btn-ghost     { background: transparent; color: var(--gray-600);
                          border: 1px solid var(--gray-200); }
        .btn-ghost:hover { background: var(--gray-100); }
        .btn-accent    { background: var(--accent); color: #fff; }
        .btn-accent:hover { opacity: .85; }
        .btn-sm { padding: .3rem .7rem; font-size: 12px; }

        /* ===== CARDS ===== */
        .card {
            background: var(--white);
            border-radius: var(--radius-lg);
            border: 1px solid var(--gray-200);
            box-shadow: var(--shadow-sm);
        }
        .card-header {
            padding: 1rem 1.25rem;
            border-bottom: 1px solid var(--gray-100);
            display: flex; align-items: center; gap: 10px;
        }
        .card-header h3 { font-size: 15px; font-weight: 700; flex: 1; }
        .card-body  { padding: 1.25rem; }

        /* ===== TABLES ===== */
        .table-wrap { overflow-x: auto; }
        table.data-table { width: 100%; border-collapse: collapse; font-size: 13.5px; }
        table.data-table th {
            text-align: left; padding: .65rem 1rem;
            background: var(--gray-50); color: var(--gray-600);
            font-size: 11px; font-weight: 700; text-transform: uppercase;
            letter-spacing: .5px; border-bottom: 1px solid var(--gray-200);
        }
        table.data-table td {
            padding: .7rem 1rem; border-bottom: 1px solid var(--gray-100);
            vertical-align: middle;
        }
        table.data-table tr:last-child td { border-bottom: none; }
        table.data-table tr:hover td { background: var(--gray-50); }
        .td-actions { display: flex; gap: 6px; }

        /* ===== BADGES ===== */
        .badge {
            display: inline-block; padding: .2rem .6rem;
            border-radius: 20px; font-size: 11px; font-weight: 700;
        }
        .badge-success  { background: var(--success-light); color: var(--success); }
        .badge-danger   { background: var(--danger-light);  color: var(--danger); }
        .badge-warning  { background: var(--accent-light);  color: #854F0B; }
        .badge-info     { background: var(--primary-light); color: var(--primary-dark); }
        .badge-gray     { background: var(--gray-100); color: var(--gray-600); }

        /* ===== FORMULAIRES ===== */
        .form-grid { display: grid; gap: 1rem; }
        .form-grid-2 { grid-template-columns: 1fr 1fr; }
        .form-grid-3 { grid-template-columns: 1fr 1fr 1fr; }
        .form-group label {
            display: block; font-size: 12px; font-weight: 700;
            color: var(--gray-600); margin-bottom: .4rem; text-transform: uppercase;
            letter-spacing: .3px;
        }
        .form-group input,
        .form-group select,
        .form-group textarea {
            width: 100%; padding: .55rem .8rem;
            border: 1px solid var(--gray-200); border-radius: var(--radius-sm);
            font-size: 13.5px; font-family: var(--font);
            background: var(--white); color: var(--gray-800);
            transition: border-color .15s;
        }
        .form-group input:focus,
        .form-group select:focus,
        .form-group textarea:focus {
            outline: none; border-color: var(--primary);
            box-shadow: 0 0 0 3px rgba(15,110,86,.12);
        }
        .form-group textarea { resize: vertical; min-height: 80px; }
        .form-hint { font-size: 11px; color: var(--gray-400); margin-top: .3rem; }
        .form-error { font-size: 11px; color: var(--danger); margin-top: .3rem; }
        .form-actions {
            display: flex; gap: .75rem; align-items: center;
            padding-top: 1rem; border-top: 1px solid var(--gray-100);
            margin-top: 1rem;
        }

        /* ===== ALERTES ===== */
        .alert {
            padding: .75rem 1rem; border-radius: var(--radius-sm);
            font-size: 13px; margin-bottom: 1rem;
            display: flex; align-items: center; gap: 8px;
        }
        .alert-success { background: var(--success-light); color: var(--success); border-left: 4px solid var(--success); }
        .alert-danger  { background: var(--danger-light);  color: var(--danger);  border-left: 4px solid var(--danger); }

        /* ===== STAT CARDS ===== */
        .stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px,1fr)); gap: 1rem; margin-bottom: 1.5rem; }
        .stat-card {
            background: var(--white); border: 1px solid var(--gray-200);
            border-radius: var(--radius-lg); padding: 1.1rem 1.25rem;
            box-shadow: var(--shadow-sm);
        }
        .stat-card .stat-label { font-size: 11px; font-weight: 700; text-transform: uppercase; letter-spacing: .5px; color: var(--gray-400); }
        .stat-card .stat-value { font-size: 26px; font-weight: 800; margin: .3rem 0 .2rem; color: var(--gray-800); }
        .stat-card .stat-sub   { font-size: 12px; color: var(--gray-400); }
        .stat-card.accent-green { border-top: 3px solid var(--primary); }
        .stat-card.accent-amber { border-top: 3px solid var(--accent); }
        .stat-card.accent-red   { border-top: 3px solid var(--danger); }
        .stat-card.accent-blue  { border-top: 3px solid #378ADD; }

        /* ===== EMPTY STATE ===== */
        .empty-state { text-align: center; padding: 3rem; color: var(--gray-400); }
        .empty-state .icon { font-size: 40px; margin-bottom: .75rem; }
        .empty-state p { font-size: 14px; }

        /* ===== PAGINATION ===== */
        .pagination { display: flex; align-items: center; gap: 4px; justify-content: center; padding: 1rem; }
        .page-btn {
            padding: .35rem .65rem; border-radius: var(--radius-sm);
            border: 1px solid var(--gray-200); background: var(--white);
            font-size: 13px; cursor: pointer; color: var(--gray-600);
            text-decoration: none; transition: all .15s;
        }
        .page-btn:hover   { border-color: var(--primary); color: var(--primary); }
        .page-btn.current { background: var(--primary); color: #fff; border-color: var(--primary); }

        @media (max-width: 900px) {
            .form-grid-2, .form-grid-3 { grid-template-columns: 1fr; }
        }
    </style>
</head>
<body>

<!-- ==================== SIDEBAR ==================== -->
<aside class="sidebar">
    <div class="sidebar-brand">
        <div class="icon-wrap"><i data-lucide="building-2"></i></div>
        <div>
            <h1>Agence Immo</h1>
            <p>ICT 318 — Jakarta EE</p>
        </div>
    </div>

    <nav class="nav-section">
        <p class="nav-section-label">Principal</p>
        <a href="${pageContext.request.contextPath}/dashboard"
           class="nav-link ${activeMenu=='dashboard'?'active':''}">
            <i data-lucide="layout-dashboard"></i> Tableau de bord
        </a>
    </nav>

    <nav class="nav-section">
        <p class="nav-section-label">Gestion</p>
        <a href="${pageContext.request.contextPath}/servlet/proprietaires"
           class="nav-link ${activeMenu=='proprietaires'?'active':''}">
            <i data-lucide="user"></i> Propriétaires
        </a>
        <a href="${pageContext.request.contextPath}/servlet/biens"
           class="nav-link ${activeMenu=='biens'?'active':''}">
            <i data-lucide="building"></i> Biens immobiliers
        </a>
        <a href="${pageContext.request.contextPath}/servlet/locataires"
           class="nav-link ${activeMenu=='locataires'?'active':''}">
            <i data-lucide="users"></i> Locataires
        </a>
        <a href="${pageContext.request.contextPath}/servlet/contrats"
           class="nav-link ${activeMenu=='contrats'?'active':''}">
            <i data-lucide="file-text"></i> Contrats de bail
        </a>
        <a href="${pageContext.request.contextPath}/servlet/paiements"
           class="nav-link ${activeMenu=='paiements'?'active':''}">
            <i data-lucide="banknote"></i> Paiements loyer
        </a>
    </nav>

    <nav class="nav-section">
        <p class="nav-section-label">Rapports</p>
        <a href="${pageContext.request.contextPath}/servlet/rapports?type=occupation"
           class="nav-link">
            <i data-lucide="trending-up"></i> Taux d'occupation
        </a>
        <a href="${pageContext.request.contextPath}/servlet/rapports?type=loyers"
           class="nav-link">
            <i data-lucide="bar-chart-3"></i> Loyers mensuel
        </a>
    </nav>


    <nav class="nav-section">
        <p class="nav-section-label">Notifications</p>
        <a href="${pageContext.request.contextPath}/sms"
           class="nav-link ${activeMenu=='sms'?'active':''}">
            <i data-lucide="message-square"></i> Envoi SMS
        </a>
    </nav>

    <div class="sidebar-footer">
        ICT 318 — Groupes de 14 · Licence 3
    </div>
</aside>

<!-- ==================== TOPBAR ==================== -->
<header class="topbar">
    <span class="topbar-breadcrumb">
        Agence Immobilière &rsaquo; <strong>${title}</strong>
    </span>
    <c:if test="${not empty sessionScope.user}">
        <div class="topbar-user">
            <div class="avatar">
                ${fn:substring(sessionScope.user, 0, 2)}
            </div>
            ${sessionScope.user}
            <a href="${pageContext.request.contextPath}/logout"
               style="margin-left:8px; font-size:12px; color:var(--gray-400);">
               Déconnexion
            </a>
        </div>
    </c:if>
</header>

<!-- ==================== CONTENU ==================== -->
<main class="main-content">
    <jsp:doBody/>
</main>

<script>lucide.createIcons();</script>
</body>
</html>