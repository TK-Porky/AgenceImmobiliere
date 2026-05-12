# Agence Immobilière - Gestion Locative (Jakarta EE 10)

Système de gestion locative complet développé en Jakarta EE 10, destiné à être déployé sur un serveur d'applications **WildFly**.

## 🚀 Fonctionnalités
- **Gestion des Propriétaires** : Enregistrement et suivi des bailleurs.
- **Parc Immobilier** : Gestion des biens (appartements, studios, villas) avec suivi de disponibilité.
- **Gestion des Locataires** : Inscription et archivage des dossiers locataires.
- **Contrats de Bail** : Génération et suivi des contrats actifs/résiliés.
- **Paiements & Quittances** : Encaissement des loyers et génération automatique de quittances en **PDF (iText 7)**.
- **Dashboard** : Vue d'ensemble des statistiques clés de l'agence.

## 🛠️ Stack Technique
- **Backend** : Jakarta EE 10 (EJB 3.2, JPA 3.0, Servlet 5.0)
- **Persistance** : Hibernate 6.2, MySQL 8.0
- **Frontend** : JSP, JSTL, Bootstrap 5, Bootstrap Icons
- **Utilitaires** : Lombok, iText 7 (PDF), BCrypt (Sécurité)
- **Serveur d'Applications** : WildFly 27+
- **Build Tool** : Maven 3.8+

## 📂 Structure du Projet (Multi-Module)
- `AgenceImmobiliere-App` (Root POM)
- `AgenceImmobiliere-War` : Interface web, Servlets et logique métier.
- `AgenceImmobiliere-Ear` : Packaging pour déploiement serveur.

## ⚙️ Configuration & Installation

### 1. Base de données
Créez une base de données MySQL nommée `agence_db`. La configuration se trouve dans `AgenceImmobiliere-War/src/main/resources/META-INF/persistence.xml`.

### 2. Compilation
À la racine du projet :
```bash
mvn clean package
```

### 3. Déploiement
Copiez le fichier généré `AgenceImmobiliere-Ear/target/AgenceImmobiliere-Ear-1.0-SNAPSHOT.ear` dans le répertoire de déploiement de WildFly :
`standalone/deployments/`

L'application sera accessible à l'adresse : `http://localhost:8080/agence`

## 🔐 Sécurité
Un `SecurityFilter` est en place.
- Identifiant par défaut (à implémenter en DB) : `admin@agence.cm`. 
- Mot de passe : `admin`.
Les mots de passe sont hachés via BCrypt.

---
*Développé dans le cadre d'un projet Jacarta EE.*
