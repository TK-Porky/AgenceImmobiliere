package cm.agence.dao;

import cm.agence.entity.BienImmobilier;
import cm.agence.entity.ContratBail;
import cm.agence.entity.Locataire;
import cm.agence.entity.Proprietaire;
import cm.agence.enums.StatutBien;
import cm.agence.enums.StatutContrat;
import cm.agence.enums.TypeBien;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ContratBailDAO extends GenericDAO {

    // ── SQL de base ──────────────────────────────────────────────────────
    private static final String SELECT_BASE =
        "SELECT c.id c_id, c.bien_id, c.locataire_id, c.date_debut, c.date_fin, " +
        "       c.loyer_mensuel_fcfa c_loyer, c.jour_echeance, c.statut c_statut, " +
        "       b.id b_id, b.reference b_ref, b.type_bien, b.superficie_m2, " +
        "       b.adresse b_adr, b.quartier, b.loyer_mensuel_fcfa b_loyer, " +
        "       b.statut b_statut, b.description, b.photo_filename, b.proprietaire_id, " +
        "       l.id l_id, l.nom l_nom, l.prenom l_prenom, l.telephone l_tel, " +
        "       l.email l_email, l.num_piece l_num, l.profession, l.caution_versee " +
        "FROM contrat_bail c " +
        "JOIN bien_immobilier b ON c.bien_id = b.id " +
        "JOIN locataire l ON c.locataire_id = l.id ";

    // ── Mapper ──────────────────────────────────────────────────────────
    private ContratBail map(ResultSet rs) throws SQLException {
        ContratBail c = new ContratBail();
        c.setId(rs.getLong("c_id"));
        Date debut = rs.getDate("date_debut");
        if (debut != null) c.setDateDebut(debut.toLocalDate());
        Date fin = rs.getDate("date_fin");
        if (fin != null) c.setDateFin(fin.toLocalDate());
        c.setLoyerMensuelFcfa(rs.getBigDecimal("c_loyer"));
        c.setJourEcheance(rs.getInt("jour_echeance"));
        String statut = rs.getString("c_statut");
        if (statut != null) c.setStatut(StatutContrat.valueOf(statut));

        BienImmobilier b = new BienImmobilier();
        b.setId(rs.getLong("b_id"));
        b.setReference(rs.getString("b_ref"));
        String type = rs.getString("type_bien");
        if (type != null) b.setTypeBien(TypeBien.valueOf(type));
        b.setSuperficieM2(rs.getBigDecimal("superficie_m2"));
        b.setAdresse(rs.getString("b_adr"));
        b.setQuartier(rs.getString("quartier"));
        b.setLoyerMensuelFcfa(rs.getBigDecimal("b_loyer"));
        String bStatut = rs.getString("b_statut");
        if (bStatut != null) b.setStatut(StatutBien.valueOf(bStatut));
        b.setDescription(rs.getString("description"));
        b.setPhotoFilename(rs.getString("photo_filename"));
        c.setBien(b);

        Locataire l = new Locataire();
        l.setId(rs.getLong("l_id"));
        l.setNom(rs.getString("l_nom"));
        l.setPrenom(rs.getString("l_prenom"));
        l.setTelephone(rs.getString("l_tel"));
        l.setEmail(rs.getString("l_email"));
        l.setNumPiece(rs.getString("l_num"));
        l.setProfession(rs.getString("profession"));
        l.setCautionVersee(rs.getBigDecimal("caution_versee"));
        c.setLocataire(l);

        return c;
    }

    // ── Lecture ──────────────────────────────────────────────────────────

    public List<ContratBail> findAll() {
        String sql = SELECT_BASE + "ORDER BY c.id DESC";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<ContratBail> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("ContratBailDAO.findAll", e);
        }
    }

    public ContratBail findById(Long id) {
        String sql = SELECT_BASE + "WHERE c.id = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("ContratBailDAO.findById id=" + id, e);
        }
    }

    public List<ContratBail> findActifs() {
        String sql = SELECT_BASE + "WHERE c.statut = 'ACTIF' ORDER BY c.id";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<ContratBail> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("ContratBailDAO.findActifs", e);
        }
    }

    /** Baux expirant dans exactement N jours ou moins (pour alertes SMS). */
    public List<ContratBail> findExpirantDans(int jours) {
        String sql = SELECT_BASE +
            "WHERE c.statut = 'ACTIF' " +
            "AND c.date_fin IS NOT NULL " +
            "AND c.date_fin <= DATE_ADD(CURDATE(), INTERVAL ? DAY)";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, jours);
            try (ResultSet rs = ps.executeQuery()) {
                List<ContratBail> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException("ContratBailDAO.findExpirantDans", e);
        }
    }

    /** Comme findById mais inclut aussi le propriétaire du bien. */
    public ContratBail findByIdWithDetails(Long id) {
        String sql =
            "SELECT c.id c_id, c.bien_id, c.locataire_id, c.date_debut, c.date_fin, " +
            "       c.loyer_mensuel_fcfa c_loyer, c.jour_echeance, c.statut c_statut, " +
            "       b.id b_id, b.reference b_ref, b.type_bien, b.superficie_m2, " +
            "       b.adresse b_adr, b.quartier, b.loyer_mensuel_fcfa b_loyer, " +
            "       b.statut b_statut, b.description, b.photo_filename, b.proprietaire_id, " +
            "       l.id l_id, l.nom l_nom, l.prenom l_prenom, l.telephone l_tel, " +
            "       l.email l_email, l.num_piece l_num, l.profession, l.caution_versee, " +
            "       p.id p_id, p.nom p_nom, p.prenom p_prenom, p.telephone p_tel2, " +
            "       p.email p_email2, p.num_piece p_num2, p.adresse p_adr2 " +
            "FROM contrat_bail c " +
            "JOIN bien_immobilier b ON c.bien_id = b.id " +
            "JOIN locataire l ON c.locataire_id = l.id " +
            "JOIN proprietaire p ON b.proprietaire_id = p.id " +
            "WHERE c.id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                ContratBail c = map(rs);
                Proprietaire p = new Proprietaire();
                p.setId(rs.getLong("p_id"));
                p.setNom(rs.getString("p_nom"));
                p.setPrenom(rs.getString("p_prenom"));
                p.setTelephone(rs.getString("p_tel2"));
                p.setEmail(rs.getString("p_email2"));
                p.setNumPiece(rs.getString("p_num2"));
                p.setAdresse(rs.getString("p_adr2"));
                c.getBien().setProprietaire(p);
                return c;
            }
        } catch (SQLException e) {
            throw new RuntimeException("ContratBailDAO.findByIdWithDetails id=" + id, e);
        }
    }

    /** Contrats actifs sans paiement pour le mois donné ET dont l'échéance est dépassée. */
    public List<ContratBail> findAvecLoyerImpaye(String moisConcerne) {
        int jourAujourdhui = LocalDate.now().getDayOfMonth();
        String sql = SELECT_BASE +
            "WHERE c.statut = 'ACTIF' " +
            "AND c.jour_echeance < ? " +
            "AND NOT EXISTS (" +
            "  SELECT 1 FROM paiement_loyer p " +
            "  WHERE p.contrat_id = c.id AND p.mois_concerne = ?" +
            ")";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, jourAujourdhui);
            ps.setString(2, moisConcerne);
            try (ResultSet rs = ps.executeQuery()) {
                List<ContratBail> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException("ContratBailDAO.findAvecLoyerImpaye", e);
        }
    }

    // ── Écriture ──────────────────────────────────────────────────────────

    public void save(ContratBail cb) {
        String sql =
            "INSERT INTO contrat_bail(bien_id, locataire_id, date_debut, date_fin, " +
            "  loyer_mensuel_fcfa, jour_echeance, statut) VALUES (?,?,?,?,?,?,?)";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, cb.getBien().getId());
            ps.setLong(2, cb.getLocataire().getId());
            ps.setDate(3, Date.valueOf(cb.getDateDebut()));
            ps.setDate(4, cb.getDateFin() != null ? Date.valueOf(cb.getDateFin()) : null);
            ps.setBigDecimal(5, cb.getLoyerMensuelFcfa());
            ps.setInt(6, cb.getJourEcheance() != null ? cb.getJourEcheance() : 5);
            ps.setString(7, cb.getStatut() != null ? cb.getStatut().name() : StatutContrat.ACTIF.name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) cb.setId(keys.getLong(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("ContratBailDAO.save", e);
        }
    }

    public void update(ContratBail cb) {
        String sql =
            "UPDATE contrat_bail SET bien_id=?, locataire_id=?, date_debut=?, date_fin=?, " +
            "  loyer_mensuel_fcfa=?, jour_echeance=?, statut=? WHERE id=?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, cb.getBien().getId());
            ps.setLong(2, cb.getLocataire().getId());
            ps.setDate(3, Date.valueOf(cb.getDateDebut()));
            ps.setDate(4, cb.getDateFin() != null ? Date.valueOf(cb.getDateFin()) : null);
            ps.setBigDecimal(5, cb.getLoyerMensuelFcfa());
            ps.setInt(6, cb.getJourEcheance() != null ? cb.getJourEcheance() : 5);
            ps.setString(7, cb.getStatut() != null ? cb.getStatut().name() : StatutContrat.ACTIF.name());
            ps.setLong(8, cb.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("ContratBailDAO.update id=" + cb.getId(), e);
        }
    }

    public void delete(Long id) {
        String sql = "DELETE FROM contrat_bail WHERE id = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("ContratBailDAO.delete id=" + id, e);
        }
    }
}
