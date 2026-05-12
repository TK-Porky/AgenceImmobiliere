package cm.agence.dao;

import cm.agence.entity.PaiementLoyer;
import jakarta.ejb.Stateless;
import java.util.List;

@Stateless
public class PaiementLoyerDAO extends GenericDAO<PaiementLoyer, Long> {

    public PaiementLoyerDAO() {
        super(PaiementLoyer.class);
    }

    public List<PaiementLoyer> findByContrat(Long contratId) {
        return em.createQuery(
            "SELECT p FROM PaiementLoyer p WHERE p.contrat.id = :cid " +
            "ORDER BY p.moisConcerne DESC", PaiementLoyer.class)
            .setParameter("cid", contratId)
            .getResultList();
    }

    public boolean isPaiementExiste(Long contratId, String moisConcerne) {
        Long count = em.createQuery(
            "SELECT COUNT(p) FROM PaiementLoyer p " +
            "WHERE p.contrat.id = :cid AND p.moisConcerne = :mois", Long.class)
            .setParameter("cid", contratId)
            .setParameter("mois", moisConcerne)
            .getSingleResult();
        return count > 0;
    }

    // Génère un numéro de quittance unique : QT-2024-001
    public String generateNumeroQuittance(String mois) {
        Long count = em.createQuery(
            "SELECT COUNT(p) FROM PaiementLoyer p WHERE p.moisConcerne = :mois", Long.class)
            .setParameter("mois", mois)
            .getSingleResult();
        return String.format("QT-%s-%03d", mois, count + 1);
    }
}