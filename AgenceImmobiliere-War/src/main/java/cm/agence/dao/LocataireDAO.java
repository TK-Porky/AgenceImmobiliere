package cm.agence.dao;

import cm.agence.entity.Locataire;
import jakarta.ejb.Stateless;
import java.util.List;

@Stateless
public class LocataireDAO extends GenericDAO<Locataire, Long> {

    public LocataireDAO() {
        super(Locataire.class);
    }

    @Override
    public List<Locataire> findAll() {
        return em.createQuery(
            "SELECT DISTINCT l FROM Locataire l LEFT JOIN FETCH l.contrats", Locataire.class)
            .getResultList();
    }

    public Locataire findByNumPiece(String numPiece) {
        try {
            return em.createQuery(
                "SELECT l FROM Locataire l WHERE l.numPiece = :num", Locataire.class)
                .setParameter("num", numPiece)
                .getSingleResult();
        } catch (jakarta.persistence.NoResultException e) {
            return null;
        }
    }

    public Locataire findByEmail(String email) {
        try {
            return em.createQuery(
                "SELECT l FROM Locataire l WHERE l.email = :email", Locataire.class)
                .setParameter("email", email)
                .getSingleResult();
        } catch (jakarta.persistence.NoResultException e) {
            return null;
        }
    }

    public List<Locataire> findLocatairesActifs() {
        return em.createQuery(
            "SELECT DISTINCT l FROM Locataire l JOIN l.contrats c WHERE c.statut = 'ACTIF'", Locataire.class)
            .getResultList();
    }
}
