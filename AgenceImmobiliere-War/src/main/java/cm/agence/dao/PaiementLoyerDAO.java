package cm.agence.dao;

import cm.agence.entity.PaiementLoyer;
import jakarta.ejb.Stateless;
import java.util.List;

@Stateless
public class PaiementLoyerDAO extends GenericDAO<PaiementLoyer, Long> {

    public PaiementLoyerDAO() {
        super(PaiementLoyer.class);
    }

    @Override
    public List<PaiementLoyer> findAll() {
        return em.createQuery(
            "SELECT p FROM PaiementLoyer p JOIN FETCH p.contrat JOIN FETCH p.contrat.bien JOIN FETCH p.contrat.locataire", 
            PaiementLoyer.class).getResultList();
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

    public List<Object[]> findLoyersMensuel(String moisDebut, String moisFin) {
        StringBuilder jpql = new StringBuilder(
            "SELECT p.moisConcerne, COUNT(p.id), " +
            "SUM(p.montantPaye), SUM(c.loyerMensuelFcfa) " +
            "FROM PaiementLoyer p JOIN p.contrat c " +
            "WHERE 1=1 "
        );
        if (moisDebut != null && !moisDebut.isBlank())
            jpql.append("AND p.moisConcerne >= :debut ");
        if (moisFin != null && !moisFin.isBlank())
            jpql.append("AND p.moisConcerne <= :fin ");
        jpql.append("GROUP BY p.moisConcerne ORDER BY p.moisConcerne DESC");

        var query = em.createQuery(jpql.toString(), Object[].class);
        if (moisDebut != null && !moisDebut.isBlank())
            query.setParameter("debut", moisDebut);
        if (moisFin != null && !moisFin.isBlank())
            query.setParameter("fin", moisFin);

        return query.getResultList();
    }

    public PaiementLoyer findByIdWithDetails(Long id) {
        try {
            return em.createQuery(
                "SELECT p FROM PaiementLoyer p JOIN FETCH p.contrat JOIN FETCH p.contrat.locataire JOIN FETCH p.contrat.bien WHERE p.id = :id", 
                PaiementLoyer.class)
                .setParameter("id", id)
                .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }
}
