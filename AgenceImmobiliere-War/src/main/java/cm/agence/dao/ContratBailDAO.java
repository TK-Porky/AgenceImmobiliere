package cm.agence.dao;

import cm.agence.entity.ContratBail;
import cm.agence.enums.StatutContrat;
import jakarta.ejb.Stateless;
import java.time.LocalDate;
import java.util.List;

@Stateless
public class ContratBailDAO extends GenericDAO<ContratBail, Long> {

    public ContratBailDAO() {
        super(ContratBail.class);
    }

    @Override
    public List<ContratBail> findAll() {
        return em.createQuery(
            "SELECT c FROM ContratBail c JOIN FETCH c.bien JOIN FETCH c.locataire", 
            ContratBail.class).getResultList();
    }

    @Override
    public ContratBail findById(Long id) {
        try {
            return em.createQuery(
                "SELECT c FROM ContratBail c JOIN FETCH c.bien JOIN FETCH c.locataire WHERE c.id = :id", 
                ContratBail.class)
                .setParameter("id", id)
                .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

    public List<ContratBail> findActifs() {
        return em.createQuery(
            "SELECT c FROM ContratBail c JOIN FETCH c.bien JOIN FETCH c.locataire WHERE c.statut = :s", ContratBail.class)
            .setParameter("s", StatutContrat.ACTIF)
            .getResultList();
    }

    // Contrats expirant dans N jours (pour SMS d'alerte)
    public List<ContratBail> findExpirantDans(int jours) {
        LocalDate limite = LocalDate.now().plusDays(jours);
        return em.createQuery(
            "SELECT c FROM ContratBail c WHERE c.statut = 'ACTIF' " +
            "AND c.dateFin IS NOT NULL AND c.dateFin <= :limite", ContratBail.class)
            .setParameter("limite", limite)
            .getResultList();
    }

    public ContratBail findByIdWithDetails(Long id) {
        try {
            return em.createQuery(
                "SELECT c FROM ContratBail c JOIN FETCH c.locataire JOIN FETCH c.bien JOIN FETCH c.bien.proprietaire WHERE c.id = :id", 
                ContratBail.class)
                .setParameter("id", id)
                .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }
}