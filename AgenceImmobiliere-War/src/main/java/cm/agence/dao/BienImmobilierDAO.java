package cm.agence.dao;

import cm.agence.entity.BienImmobilier;
import cm.agence.entity.Proprietaire;
import cm.agence.enums.StatutBien;
import cm.agence.enums.TypeBien;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BienImmobilierDAO extends GenericDAO {

    // ── SQL de base (colonnes explicites, pas de *) ─────────────────────
    private static final String SELECT_WITH_PROP =
        "SELECT b.id, b.reference, b.type_bien, b.superficie_m2, b.adresse, b.quartier, " +
        "       b.loyer_mensuel_fcfa, b.proprietaire_id, b.statut, b.description, b.photo_filename, " +
        "       p.id p_id, p.nom p_nom, p.prenom p_prenom, p.telephone p_tel, " +
        "       p.email p_email, p.num_piece p_num, p.adresse p_adr " +
        "FROM bien_immobilier b JOIN proprietaire p ON b.proprietaire_id = p.id ";

    // ── Mapper ──────────────────────────────────────────────────────────
    private BienImmobilier map(ResultSet rs) throws SQLException {
        BienImmobilier b = new BienImmobilier();
        b.setId(rs.getLong("id"));
        b.setReference(rs.getString("reference"));
        String type = rs.getString("type_bien");
        if (type != null) b.setTypeBien(TypeBien.valueOf(type));
        b.setSuperficieM2(rs.getBigDecimal("superficie_m2"));
        b.setAdresse(rs.getString("adresse"));
        b.setQuartier(rs.getString("quartier"));
        b.setLoyerMensuelFcfa(rs.getBigDecimal("loyer_mensuel_fcfa"));
        String statut = rs.getString("statut");
        if (statut != null) b.setStatut(StatutBien.valueOf(statut));
        b.setDescription(rs.getString("description"));
        b.setPhotoFilename(rs.getString("photo_filename"));

        Proprietaire p = new Proprietaire();
        p.setId(rs.getLong("p_id"));
        p.setNom(rs.getString("p_nom"));
        p.setPrenom(rs.getString("p_prenom"));
        p.setTelephone(rs.getString("p_tel"));
        p.setEmail(rs.getString("p_email"));
        p.setNumPiece(rs.getString("p_num"));
        p.setAdresse(rs.getString("p_adr"));
        b.setProprietaire(p);
        return b;
    }

    // ── Lecture ──────────────────────────────────────────────────────────

    public List<BienImmobilier> findAll() {
        return query(SELECT_WITH_PROP + "ORDER BY b.reference");
    }

    public List<BienImmobilier> findAllWithProprietaire() {
        return findAll();
    }

    public BienImmobilier findById(Long id) {
        String sql = SELECT_WITH_PROP + "WHERE b.id = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("BienImmobilierDAO.findById id=" + id, e);
        }
    }

    public List<BienImmobilier> findByStatut(StatutBien statut) {
        String sql = SELECT_WITH_PROP + "WHERE b.statut = ? ORDER BY b.reference";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, statut.name());
            try (ResultSet rs = ps.executeQuery()) {
                List<BienImmobilier> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException("BienImmobilierDAO.findByStatut", e);
        }
    }

    public List<BienImmobilier> findByStatutWithProprietaire(StatutBien statut) {
        return findByStatut(statut);
    }

    /**
     * Rapport d'occupation : chaque bien avec son propriétaire ET le locataire
     * du contrat ACTIF (si existant), via LEFT JOIN.
     */
    public List<BienImmobilier> findAllForOccupationReport(StatutBien filtreStatut) {
        StringBuilder sql = new StringBuilder(
            "SELECT b.id, b.reference, b.type_bien, b.superficie_m2, b.adresse, b.quartier, " +
            "       b.loyer_mensuel_fcfa, b.proprietaire_id, b.statut, b.description, b.photo_filename, " +
            "       p.id p_id, p.nom p_nom, p.prenom p_prenom, p.telephone p_tel, " +
            "       p.email p_email, p.num_piece p_num, p.adresse p_adr, " +
            "       CONCAT(l.prenom, ' ', l.nom) AS locataire_actif " +
            "FROM bien_immobilier b " +
            "JOIN proprietaire p ON b.proprietaire_id = p.id " +
            "LEFT JOIN contrat_bail c ON c.bien_id = b.id AND c.statut = 'ACTIF' " +
            "LEFT JOIN locataire l ON l.id = c.locataire_id "
        );
        if (filtreStatut != null) sql.append("WHERE b.statut = ? ");
        sql.append("ORDER BY b.reference");

        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            if (filtreStatut != null) ps.setString(1, filtreStatut.name());
            try (ResultSet rs = ps.executeQuery()) {
                List<BienImmobilier> list = new ArrayList<>();
                while (rs.next()) {
                    BienImmobilier b = map(rs);
                    b.setLocataireActifNom(rs.getString("locataire_actif"));
                    list.add(b);
                }
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException("BienImmobilierDAO.findAllForOccupationReport", e);
        }
    }

    public long countByStatut(StatutBien statut) {
        String sql = statut == null
            ? "SELECT COUNT(*) FROM bien_immobilier"
            : "SELECT COUNT(*) FROM bien_immobilier WHERE statut = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (statut != null) ps.setString(1, statut.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw new RuntimeException("BienImmobilierDAO.countByStatut", e);
        }
    }

    /** Génère une référence unique : IMM-0001, IMM-0002… */
    public String generateReference() {
        String sql = "SELECT COUNT(*) FROM bien_immobilier";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            long count = rs.next() ? rs.getLong(1) : 0L;
            return String.format("IMM-%04d", count + 1);
        } catch (SQLException e) {
            throw new RuntimeException("BienImmobilierDAO.generateReference", e);
        }
    }

    // ── Écriture ──────────────────────────────────────────────────────────

    public void save(BienImmobilier b) {
        String sql =
            "INSERT INTO bien_immobilier(reference, type_bien, superficie_m2, adresse, quartier, " +
            "  loyer_mensuel_fcfa, proprietaire_id, statut, description, photo_filename) " +
            "VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, b.getReference());
            ps.setString(2, b.getTypeBien() != null ? b.getTypeBien().name() : null);
            ps.setBigDecimal(3, b.getSuperficieM2());
            ps.setString(4, b.getAdresse());
            ps.setString(5, b.getQuartier());
            ps.setBigDecimal(6, b.getLoyerMensuelFcfa());
            ps.setLong(7, b.getProprietaire().getId());
            ps.setString(8, b.getStatut() != null ? b.getStatut().name() : StatutBien.DISPONIBLE.name());
            ps.setString(9, b.getDescription());
            ps.setString(10, b.getPhotoFilename());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) b.setId(keys.getLong(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("BienImmobilierDAO.save", e);
        }
    }

    public void update(BienImmobilier b) {
        String sql =
            "UPDATE bien_immobilier SET type_bien=?, superficie_m2=?, adresse=?, quartier=?, " +
            "  loyer_mensuel_fcfa=?, proprietaire_id=?, statut=?, description=?, photo_filename=? " +
            "WHERE id=?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getTypeBien() != null ? b.getTypeBien().name() : null);
            ps.setBigDecimal(2, b.getSuperficieM2());
            ps.setString(3, b.getAdresse());
            ps.setString(4, b.getQuartier());
            ps.setBigDecimal(5, b.getLoyerMensuelFcfa());
            ps.setLong(6, b.getProprietaire().getId());
            ps.setString(7, b.getStatut() != null ? b.getStatut().name() : StatutBien.DISPONIBLE.name());
            ps.setString(8, b.getDescription());
            ps.setString(9, b.getPhotoFilename());
            ps.setLong(10, b.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("BienImmobilierDAO.update id=" + b.getId(), e);
        }
    }

    /** Met à jour uniquement le statut (utilisé par ContratBailService). */
    public void updateStatut(Long bienId, StatutBien statut) {
        String sql = "UPDATE bien_immobilier SET statut = ? WHERE id = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, statut.name());
            ps.setLong(2, bienId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("BienImmobilierDAO.updateStatut", e);
        }
    }

    public void delete(Long id) {
        String sql = "DELETE FROM bien_immobilier WHERE id = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("BienImmobilierDAO.delete id=" + id, e);
        }
    }

    // ── Helper ────────────────────────────────────────────────────────────
    private List<BienImmobilier> query(String sql) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<BienImmobilier> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("BienImmobilierDAO.query", e);
        }
    }
}
