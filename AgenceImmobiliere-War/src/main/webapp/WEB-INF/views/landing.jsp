<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Agence Immobilière — Gestion de parc locatif</title>
    <script src="https://unpkg.com/lucide@0.417.0/dist/umd/lucide.min.js"></script>
    <style>
        *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }
        :root {
            --primary:       #0F6E56;
            --primary-dark:  #085041;
            --primary-light: #E1F5EE;
            --accent:        #EF9F27;
            --accent-light:  #FAEEDA;
            --gray-50:       #F8F9FA;
            --gray-100:      #F1EFE8;
            --gray-200:      #D3D1C7;
            --gray-400:      #888780;
            --gray-600:      #5F5E5A;
            --gray-800:      #2C2C2A;
            --white:         #FFFFFF;
            --radius-sm:     6px;
            --radius-md:     12px;
            --radius-lg:     18px;
            --shadow-md:     0 6px 24px rgba(0,0,0,.10);
            --shadow-lg:     0 16px 48px rgba(0,0,0,.14);
            --font:          'Segoe UI', system-ui, sans-serif;
        }
        body { font-family: var(--font); color: var(--gray-800); background: var(--white); }
        a { text-decoration: none; }
        i[data-lucide] { display: inline-flex; width: 20px; height: 20px; stroke-width: 2; vertical-align: middle; }

        /* ── TOPNAV ─────────────────────────────────────────────────────── */
        .topnav {
            position: sticky; top: 0; z-index: 99;
            background: rgba(255,255,255,.92);
            backdrop-filter: blur(12px);
            border-bottom: 1px solid var(--gray-200);
            display: flex; align-items: center; justify-content: space-between;
            padding: .75rem 4vw;
        }
        .topnav-brand { display: flex; align-items: center; gap: 10px; }
        .topnav-brand .logo-box {
            width: 36px; height: 36px; background: var(--primary);
            border-radius: var(--radius-sm);
            display: flex; align-items: center; justify-content: center;
        }
        .topnav-brand .logo-box i[data-lucide] { width: 20px; height: 20px; stroke: #fff; }
        .topnav-brand span { font-size: 15px; font-weight: 800; color: var(--gray-800); }
        .topnav-brand small { font-size: 11px; color: var(--gray-400); margin-left: 6px; }
        .topnav-cta {
            display: flex; gap: .6rem; align-items: center;
        }
        .btn { display: inline-flex; align-items: center; gap: 6px; padding: .5rem 1.1rem; border-radius: var(--radius-sm); font-size: 13.5px; font-weight: 600; border: none; cursor: pointer; transition: all .15s; }
        .btn-outline { background: transparent; color: var(--primary); border: 1.5px solid var(--primary); }
        .btn-outline:hover { background: var(--primary-light); }
        .btn-primary { background: var(--primary); color: #fff; }
        .btn-primary:hover { background: var(--primary-dark); }
        .btn-accent { background: var(--accent); color: #fff; }
        .btn-accent:hover { opacity: .88; }
        .btn-lg { padding: .75rem 1.75rem; font-size: 15px; border-radius: var(--radius-md); }

        /* ── HERO ───────────────────────────────────────────────────────── */
        .hero {
            background: linear-gradient(135deg, var(--primary-dark) 0%, var(--primary) 60%, #1A8A6D 100%);
            color: #fff;
            padding: 6rem 4vw 5rem;
            position: relative; overflow: hidden;
        }
        .hero::before {
            content: '';
            position: absolute; inset: 0;
            background: url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%23ffffff' fill-opacity='0.04'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E") repeat;
        }
        .hero-inner { max-width: 960px; margin: 0 auto; position: relative; z-index: 1; }
        .hero-badge {
            display: inline-flex; align-items: center; gap: 6px;
            background: rgba(255,255,255,.15); border: 1px solid rgba(255,255,255,.25);
            color: rgba(255,255,255,.9); border-radius: 20px;
            padding: .3rem .85rem; font-size: 12px; font-weight: 600;
            margin-bottom: 1.5rem;
        }
        .hero h1 {
            font-size: clamp(2rem, 5vw, 3.25rem);
            font-weight: 900; line-height: 1.12;
            margin-bottom: 1.2rem;
        }
        .hero h1 span { color: var(--accent); }
        .hero p {
            font-size: clamp(1rem, 2vw, 1.2rem);
            color: rgba(255,255,255,.8);
            max-width: 600px; line-height: 1.6; margin-bottom: 2.5rem;
        }
        .hero-actions { display: flex; gap: 1rem; flex-wrap: wrap; }
        .hero-stats {
            display: flex; gap: 2.5rem; margin-top: 4rem;
            padding-top: 2rem; border-top: 1px solid rgba(255,255,255,.15);
            flex-wrap: wrap;
        }
        .hero-stat-val { font-size: 2rem; font-weight: 900; color: var(--accent); }
        .hero-stat-lbl { font-size: 13px; color: rgba(255,255,255,.65); margin-top: 2px; }

        /* ── SECTION COMMUNES ───────────────────────────────────────────── */
        section { padding: 5rem 4vw; }
        .section-inner { max-width: 960px; margin: 0 auto; }
        .section-label { font-size: 11px; font-weight: 800; text-transform: uppercase; letter-spacing: 1.5px; color: var(--primary); margin-bottom: .6rem; }
        .section-title { font-size: clamp(1.5rem, 3vw, 2.1rem); font-weight: 800; margin-bottom: .75rem; }
        .section-sub { font-size: 15px; color: var(--gray-600); max-width: 600px; line-height: 1.6; }

        /* ── FEATURES ────────────────────────────────────────────────────── */
        .features { background: var(--gray-50); }
        .features-grid {
            display: grid; grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
            gap: 1.25rem; margin-top: 3rem;
        }
        .feature-card {
            background: var(--white); border: 1px solid var(--gray-200);
            border-radius: var(--radius-lg); padding: 1.75rem;
            box-shadow: var(--shadow-md);
            transition: transform .2s, box-shadow .2s;
        }
        .feature-card:hover { transform: translateY(-4px); box-shadow: var(--shadow-lg); }
        .feature-icon {
            width: 48px; height: 48px; border-radius: var(--radius-md);
            display: flex; align-items: center; justify-content: center;
            margin-bottom: 1.1rem;
        }
        .feature-icon.green  { background: var(--primary-light); }
        .feature-icon.amber  { background: var(--accent-light); }
        .feature-icon.blue   { background: #E8F2FF; }
        .feature-icon.red    { background: #FCEBEB; }
        .feature-icon.purple { background: #F3EEFF; }
        .feature-icon.teal   { background: #E1F7F5; }
        .feature-icon.green  i[data-lucide] { width: 24px; height: 24px; color: var(--primary); }
        .feature-icon.amber  i[data-lucide] { width: 24px; height: 24px; color: var(--accent); }
        .feature-icon.blue   i[data-lucide] { width: 24px; height: 24px; color: #2563EB; }
        .feature-icon.red    i[data-lucide] { width: 24px; height: 24px; color: #E24B4A; }
        .feature-icon.purple i[data-lucide] { width: 24px; height: 24px; color: #7C3AED; }
        .feature-icon.teal   i[data-lucide] { width: 24px; height: 24px; color: #0D9488; }
        .feature-card h3 { font-size: 15px; font-weight: 700; margin-bottom: .5rem; }
        .feature-card p  { font-size: 13.5px; color: var(--gray-600); line-height: 1.6; }

        /* ── MODULES ─────────────────────────────────────────────────────── */
        .modules-list {
            display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
            gap: .75rem; margin-top: 2.5rem;
        }
        .module-item {
            display: flex; align-items: center; gap: 12px;
            background: var(--white); border: 1px solid var(--gray-200);
            border-radius: var(--radius-md); padding: 1rem 1.2rem;
            font-size: 13.5px; font-weight: 600;
        }
        .module-dot {
            width: 36px; height: 36px; border-radius: var(--radius-sm);
            background: var(--primary-light); flex-shrink: 0;
            display: flex; align-items: center; justify-content: center;
        }
        .module-dot i[data-lucide] { width: 18px; height: 18px; color: var(--primary); }

        /* ── STACK ───────────────────────────────────────────────────────── */
        .stack { background: var(--gray-800); color: #fff; }
        .stack .section-label { color: var(--accent); }
        .stack .section-title { color: #fff; }
        .stack .section-sub   { color: var(--gray-400); }
        .stack-grid {
            display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
            gap: 1rem; margin-top: 3rem;
        }
        .stack-item {
            background: rgba(255,255,255,.06); border: 1px solid rgba(255,255,255,.1);
            border-radius: var(--radius-md); padding: 1.25rem 1rem;
            text-align: center;
        }
        .stack-item .si-label { font-size: 11px; color: var(--gray-400); text-transform: uppercase; letter-spacing: .8px; margin-bottom: .4rem; }
        .stack-item .si-val   { font-size: 15px; font-weight: 700; color: var(--white); }
        .stack-item i[data-lucide] { color: var(--accent); margin-bottom: .5rem; width:24px; height:24px; }

        /* ── CTA ─────────────────────────────────────────────────────────── */
        .cta-section {
            background: linear-gradient(135deg, var(--accent-light) 0%, var(--primary-light) 100%);
            text-align: center;
        }
        .cta-section .section-title { color: var(--gray-800); }
        .cta-section .section-sub   { margin: .75rem auto 2rem; }

        /* ── FOOTER ──────────────────────────────────────────────────────── */
        footer {
            background: var(--gray-800); color: var(--gray-400);
            padding: 1.75rem 4vw;
            display: flex; align-items: center; justify-content: space-between;
            font-size: 12.5px; flex-wrap: wrap; gap: .5rem;
        }
        footer a { color: var(--gray-400); }
        footer .footer-brand { font-weight: 700; color: var(--white); }

        @media (max-width: 640px) {
            .hero-stats { gap: 1.5rem; }
            .topnav-brand small { display: none; }
        }
    </style>
</head>
<body>

<!-- ═══════════════════════ TOPNAV ═══════════════════════ -->
<nav class="topnav">
    <div class="topnav-brand">
        <div class="logo-box"><i data-lucide="building-2"></i></div>
        <span>Agence Immobilière</span>
        <small>ICT 318 · Jakarta EE</small>
    </div>
    <div class="topnav-cta">
        <a href="${pageContext.request.contextPath}/login" class="btn btn-outline">
            <i data-lucide="log-in"></i> Connexion
        </a>
    </div>
</nav>

<!-- ═══════════════════════ HERO ════════════════════════ -->
<section class="hero">
    <div class="hero-inner">
        <div class="hero-badge">
            <i data-lucide="zap" style="width:13px;height:13px;"></i>
            Plateforme de gestion locative · Licence 3
        </div>
        <h1>Gérez votre parc immobilier<br/><span>simplement et efficacement</span></h1>
        <p>Une application Jakarta EE complète pour administrer propriétaires, biens, locataires,
           contrats de bail, paiements de loyer — avec rapports PDF, export CSV et notifications SMS.</p>
        <div class="hero-actions">
            <a href="${pageContext.request.contextPath}/login" class="btn btn-accent btn-lg">
                <i data-lucide="log-in"></i> Accéder à l'application
            </a>
        </div>
        <div class="hero-stats">
            <div>
                <div class="hero-stat-val">5</div>
                <div class="hero-stat-lbl">Modules métier</div>
            </div>
            <div>
                <div class="hero-stat-val">100%</div>
                <div class="hero-stat-lbl">JDBC sans ORM</div>
            </div>
            <div>
                <div class="hero-stat-val">PDF</div>
                <div class="hero-stat-lbl">Quittances & rapports</div>
            </div>
            <div>
                <div class="hero-stat-val">SMS</div>
                <div class="hero-stat-lbl">Relances automatiques</div>
            </div>
        </div>
    </div>
</section>

<!-- ═══════════════════════ FEATURES ════════════════════ -->
<section class="features">
    <div class="section-inner">
        <p class="section-label">Fonctionnalités</p>
        <h2 class="section-title">Tout ce dont vous avez besoin</h2>
        <p class="section-sub">Chaque fonctionnalité a été conçue pour couvrir le cycle de vie complet
           d'une agence immobilière.</p>

        <div class="features-grid">
            <div class="feature-card">
                <div class="feature-icon green"><i data-lucide="building"></i></div>
                <h3>Gestion des biens</h3>
                <p>Référencez vos biens (appartement, villa, bureau…), suivez leur statut (disponible, loué, en travaux) et gérez les photos.</p>
            </div>
            <div class="feature-card">
                <div class="feature-icon amber"><i data-lucide="users"></i></div>
                <h3>Locataires & propriétaires</h3>
                <p>Créez et gérez les fiches complètes de chaque locataire et propriétaire avec leurs coordonnées et pièces d'identité.</p>
            </div>
            <div class="feature-card">
                <div class="feature-icon blue"><i data-lucide="file-text"></i></div>
                <h3>Contrats de bail</h3>
                <p>Établissez les contrats, définissez le loyer, le jour d'échéance et la durée. Générez le bail en PDF en un clic.</p>
            </div>
            <div class="feature-card">
                <div class="feature-icon teal"><i data-lucide="banknote"></i></div>
                <h3>Paiements de loyer</h3>
                <p>Enregistrez chaque paiement, calculez les pénalités de retard et éditez automatiquement les quittances numérotées.</p>
            </div>
            <div class="feature-card">
                <div class="feature-icon red"><i data-lucide="message-square"></i></div>
                <h3>Notifications SMS</h3>
                <p>Envoyez des relances loyer et des alertes d'expiration de bail via modem GSM (SMSLib) ou en mode groupé.</p>
            </div>
            <div class="feature-card">
                <div class="feature-icon purple"><i data-lucide="bar-chart-3"></i></div>
                <h3>Rapports & exports</h3>
                <p>Consultez le taux d'occupation et les loyers mensuels. Exportez en PDF (iText 7) ou en CSV pour Excel.</p>
            </div>
        </div>
    </div>
</section>

<!-- ═══════════════════════ MODULES ═════════════════════ -->
<section>
    <div class="section-inner">
        <p class="section-label">Modules de l'application</p>
        <h2 class="section-title">Une couverture fonctionnelle complète</h2>
        <p class="section-sub">L'application est organisée autour de 5 entités métier interconnectées.</p>

        <div class="modules-list">
            <div class="module-item">
                <div class="module-dot"><i data-lucide="user"></i></div>
                Propriétaires
            </div>
            <div class="module-item">
                <div class="module-dot"><i data-lucide="building"></i></div>
                Biens immobiliers
            </div>
            <div class="module-item">
                <div class="module-dot"><i data-lucide="users"></i></div>
                Locataires
            </div>
            <div class="module-item">
                <div class="module-dot"><i data-lucide="file-text"></i></div>
                Contrats de bail
            </div>
            <div class="module-item">
                <div class="module-dot"><i data-lucide="banknote"></i></div>
                Paiements de loyer
            </div>
            <div class="module-item">
                <div class="module-dot"><i data-lucide="trending-up"></i></div>
                Rapport occupation
            </div>
            <div class="module-item">
                <div class="module-dot"><i data-lucide="bar-chart-3"></i></div>
                Loyers mensuels
            </div>
            <div class="module-item">
                <div class="module-dot"><i data-lucide="message-square"></i></div>
                Notifications SMS
            </div>
        </div>
    </div>
</section>

<!-- ═══════════════════════ STACK ════════════════════════ -->
<section class="stack">
    <div class="section-inner">
        <p class="section-label">Stack technique</p>
        <h2 class="section-title">Conçu avec des technologies Jakarta EE</h2>
        <p class="section-sub">Architecture multi-couches : Servlet → Service → DAO (JDBC) → MySQL, sans ORM.</p>

        <div class="stack-grid">
            <div class="stack-item">
                <div><i data-lucide="server"></i></div>
                <div class="si-label">Serveur</div>
                <div class="si-val">Tomcat / WildFly</div>
            </div>
            <div class="stack-item">
                <div><i data-lucide="layers"></i></div>
                <div class="si-label">Framework</div>
                <div class="si-val">Jakarta EE 10</div>
            </div>
            <div class="stack-item">
                <div><i data-lucide="database"></i></div>
                <div class="si-label">Persistance</div>
                <div class="si-val">JDBC + MySQL 8</div>
            </div>
            <div class="stack-item">
                <div><i data-lucide="file-text"></i></div>
                <div class="si-label">PDF</div>
                <div class="si-val">iText 7</div>
            </div>
            <div class="stack-item">
                <div><i data-lucide="message-square"></i></div>
                <div class="si-label">SMS</div>
                <div class="si-val">SMSLib 3.5</div>
            </div>
            <div class="stack-item">
                <div><i data-lucide="code-2"></i></div>
                <div class="si-label">Build</div>
                <div class="si-val">Maven 3 · Java 17</div>
            </div>
            <div class="stack-item">
                <div><i data-lucide="layout-template"></i></div>
                <div class="si-label">UI</div>
                <div class="si-val">JSP · Lucide Icons</div>
            </div>
            <div class="stack-item">
                <div><i data-lucide="shield-check"></i></div>
                <div class="si-label">Sécurité</div>
                <div class="si-val">Filter + Session</div>
            </div>
        </div>
    </div>
</section>

<!-- ═══════════════════════ CTA ══════════════════════════ -->
<section class="cta-section">
    <div class="section-inner">
        <p class="section-label">Prêt à commencer ?</p>
        <h2 class="section-title">Connectez-vous à votre espace</h2>
        <p class="section-sub">Identifiant : <strong>admin</strong> · Mot de passe : <strong>admin</strong></p>
        <a href="${pageContext.request.contextPath}/login" class="btn btn-primary btn-lg">
            <i data-lucide="log-in"></i> Accéder à l'application
        </a>
    </div>
</section>

<!-- ═══════════════════════ FOOTER ══════════════════════ -->
<footer>
    <span><span class="footer-brand">Agence Immobilière</span> — Application Jakarta EE</span>
    <span>Licence 3 · Groupe 14 · ICT 318 · 2024–2025</span>
    <a href="${pageContext.request.contextPath}/login">Connexion →</a>
</footer>

<script>lucide.createIcons();</script>
</body>
</html>
