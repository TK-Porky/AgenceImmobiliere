package cm.agence.dao;

import cm.agence.entity.BienImmobilier;
import cm.agence.enums.StatutBien;
import jakarta.ejb.Stateless;
import java.util.List;

@Stateless
public class BienImmobilierDAO extends GenericDAO<BienImmobilier, Long> {

    public BienImmobilierDAO() {
        super(BienImmobilier.class);
    }

    @Override
    public List<BienImmobilier> findAll() {
        return em.createQuery(
            "SELECT b FROM BienImmobilier b JOIN FETCH b.proprietaire", BienImmobilier.class)
            .getResultList();
    }

    public List<BienImmobilier> findByStatut(StatutBien statut) {
        return em.createQuery(
            "SELECT b FROM BienImmobilier b WHERE b.statut = :statut", BienImmobilier.class)
            .setParameter("statut", statut)
            .getResultList();
    }

    public List<BienImmobilier> findByStatutWithProprietaire(StatutBien statut) {
        return em.createQuery(
            "SELECT b FROM BienImmobilier b JOIN FETCH b.proprietaire WHERE b.statut = :statut", BienImmobilier.class)
            .setParameter("statut", statut)
            .getResultList();
    }

    public List<BienImmobilier> findByProprietaire(Long proprietaireId) {
        return em.createQuery(
            "SELECT b FROM BienImmobilier b WHERE b.proprietaire.id = :pid", BienImmobilier.class)
            .setParameter("pid", proprietaireId)
            .getResultList();
    }

    public long countByStatut(StatutBien statut) {
        if (statut == null) {
            return em.createQuery("SELECT COUNT(b) FROM BienImmobilier b", Long.class).getSingleResult();
        }
        return em.createQuery(
            "SELECT COUNT(b) FROM BienImmobilier b WHERE b.statut = :statut", Long.class)
            .setParameter("statut", statut)
            .getSingleResult();
    }
    
    // Référence automatique : IMM-0001, IMM-0002...
    public String generateReference() {
        Long count = em.createQuery(
            "SELECT COUNT(b) FROM BienImmobilier b", Long.class).getSingleResult();
        return String.format("IMM-%04d", count + 1);
    }

    public List<BienImmobilier> findAllWithProprietaire() {
        return em.createQuery(
            "SELECT b FROM BienImmobilier b JOIN FETCH b.proprietaire", BienImmobilier.class)
            .getResultList();
    }
}