package cm.agence.dao;

import cm.agence.entity.Proprietaire;
import jakarta.ejb.Stateless;
import java.util.List;

@Stateless
public class ProprietaireDAO extends GenericDAO<Proprietaire, Long> {

    public ProprietaireDAO() {
        super(Proprietaire.class);
    }

    @Override
    public List<Proprietaire> findAll() {
        return em.createQuery(
            "SELECT DISTINCT p FROM Proprietaire p LEFT JOIN FETCH p.biens", Proprietaire.class)
            .getResultList();
    }

    public Proprietaire findByEmail(String email) {
        try {
            return em.createQuery(
                "SELECT p FROM Proprietaire p WHERE p.email = :email", Proprietaire.class)
                .setParameter("email", email)
                .getSingleResult();
        } catch (jakarta.persistence.NoResultException e) {
            return null;
        }
    }

    public Proprietaire findByNumPiece(String numPiece) {
        try {
            return em.createQuery(
                "SELECT p FROM Proprietaire p WHERE p.numPiece = :num", Proprietaire.class)
                .setParameter("num", numPiece)
                .getSingleResult();
        } catch (jakarta.persistence.NoResultException e) {
            return null;
        }
    }

    public List<Proprietaire> findAllWithBiens() {
        return em.createQuery(
            "SELECT DISTINCT p FROM Proprietaire p LEFT JOIN FETCH p.biens", Proprietaire.class)
            .getResultList();
    }
}
