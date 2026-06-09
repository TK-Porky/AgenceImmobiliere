package cm.agence.dao;

import cm.agence.entity.BienImmobilier;
import cm.agence.entity.ContratBail;
import cm.agence.entity.Locataire;
import cm.agence.entity.PaiementLoyer;
import cm.agence.enums.ModePaiement;
import cm.agence.enums.StatutBien;
import cm.agence.enums.StatutContrat;
import cm.agence.enums.TypeBien;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaiementLoyerDAO extends GenericDAO {

    // ── SQL de base ──────────────────────────────────────────────────────
    private static final String SELECT_BASE =
        "SELECT p.id p_id, p.contrat_id, p.mois_concerne, p.montant_paye, " +
        "       p.date_paiement, p.mode, p.numero_quittance, p.penalite_retard, " +
        "       c.id c_id, c.bien_id, c.locataire_id, c.loyer_mensuel_fcfa c_loyer, " +
        "       c.jour_echeance, c.statut c_statut, c.date_debut, c.date_fin, " +
        "       b.id b_id, b.reference b_ref, b.adresse b_adr, b.type_bien, " +
        "       b.loyer_mensuel_fcfa b_loyer, b.statut b_statut, b.superficie_m2, " +
        "       b.quartier, b.description, b.photo_filename, b.proprietaire_id, " +
        "       l.id l_id, l.nom l_nom, l.prenom l_prenom, l.telephone l_tel, " +
        "       l.email l_email, l.num_piece l_num, l.profession, l.caution_versee " +
        "FROM paiement_loyer p " +
        "JOIN contrat_bail c ON p.contrat_id = c.id " +
        "JOIN bien_immobilier b ON c.bien_id = b.id " +
        "JOIN locataire l ON c.locataire_id = l.id ";

    // ── Mapper ──────────────────────────────────────────────────────────
    private PaiementLoyer map(ResultSet rs) throws SQLException {
        PaiementLoyer p = new PaiementLoyer();
        p.setId(rs.getLong("p_id"));
        p.setMoisConcerne(rs.getString("mois_concerne"));
        p.setMontantPaye(rs.getBigDecimal("montant_paye"));
        Date dp = rs.getDate("date_paiement");
        if (dp != null) p.setDatePaiement(dp.toLocalDate());
        String mode = rs.getString("mode");
        if (mode != null) p.setMode(ModePaiement.valueOf(mode));
        p.setNumeroQuittance(rs.getString("numero_quittance"));
        p.setPenaliteRetard(rs.getBigDecimal("penalite_retard"));

        ContratBail c = new ContratBail();
        c.setId(rs.getLong("c_id"));
        c.setLoyerMensuelFcfa(rs.getBigDecimal("c_loyer"));
        c.setJourEcheance(rs.getInt("jour_echeance"));
        String cs = rs.getString("c_statut");
        if (cs != null) c.setStatut(StatutContrat.valueOf(cs));
        Date cd = rs.getDate("date_debut");
        if (cd != null) c.setDateDebut(cd.toLocalDate());
        Date cf = rs.getDate("date_fin");
        if (cf != null) c.setDateFin(cf.toLocalDate());

        BienImmobilier b = new BienImmobilier();
        b.setId(rs.getLong("b_id"));
        b.setReference(rs.getString("b_ref"));
        b.setAdresse(rs.getString("b_adr"));
        String bt = rs.getString("type_bien");
        if (bt != null) b.setTypeBien(TypeBien.valueOf(bt));
        b.setLoyerMensuelFcfa(rs.getBigDecimal("b_loyer"));
        String bs = rs.getString("b_statut");
        if (bs != null) b.setStatut(StatutBien.valueOf(bs));
        b.setSuperficieM2(rs.getBigDecimal("superficie_m2"));
        b.setQuartier(rs.getString("quartier"));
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

        p.setContrat(c);
        return p;
    }

    // ── Lecture ──────────────────────────────────────────────────────────

    public List<PaiementLoyer> findAll() {
        String sql = SELECT_BASE + "ORDER BY p.date_paiement DESC, p.id DESC";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<PaiementLoyer> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("PaiementLoyerDAO.findAll", e);
        }
    }

    public PaiementLoyer findById(Long id) {
        return findByIdWithDetails(id);
    }

    public PaiementLoyer findByIdWithDetails(Long id) {
        String sql = SELECT_BASE + "WHERE p.id = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("PaiementLoyerDAO.findByIdWithDetails id=" + id, e);
        }
    }

    public List<PaiementLoyer> findByContrat(Long contratId) {
        String sql = SELECT_BASE + "WHERE p.contrat_id = ? ORDER BY p.mois_concerne DESC";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, contratId);
            try (ResultSet rs = ps.executeQuery()) {
                List<PaiementLoyer> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException("PaiementLoyerDAO.findByContrat", e);
        }
    }

    public boolean isPaiementExiste(Long contratId, String moisConcerne) {
        String sql = "SELECT COUNT(*) FROM paiement_loyer WHERE contrat_id = ? AND mois_concerne = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, contratId);
            ps.setString(2, moisConcerne);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("PaiementLoyerDAO.isPaiementExiste", e);
        }
    }

    /** Génère un numéro de quittance unique : QT-AAAA-MM-001 */
    public String generateNumeroQuittance(String mois) {
        String sql = "SELECT COUNT(*) FROM paiement_loyer WHERE mois_concerne = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, mois);
            try (ResultSet rs = ps.executeQuery()) {
                long count = rs.next() ? rs.getLong(1) : 0L;
                return String.format("QT-%s-%03d", mois, count + 1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("PaiementLoyerDAO.generateNumeroQuittance", e);
        }
    }

    /**
     * Rapport loyers mensuels : [moisConcerne, nbPaiements, totalCollecté, totalAttendu]
     */
    public List<Object[]> findLoyersMensuel(String moisDebut, String moisFin) {
        StringBuilder sql = new StringBuilder(
            "SELECT p.mois_concerne, COUNT(p.id), SUM(p.montant_paye), SUM(c.loyer_mensuel_fcfa) " +
            "FROM paiement_loyer p JOIN contrat_bail c ON p.contrat_id = c.id WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();
        if (moisDebut != null && !moisDebut.isBlank()) { sql.append("AND p.mois_concerne >= ? "); params.add(moisDebut); }
        if (moisFin   != null && !moisFin.isBlank())   { sql.append("AND p.mois_concerne <= ? "); params.add(moisFin); }
        sql.append("GROUP BY p.mois_concerne ORDER BY p.mois_concerne DESC");

        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setString(i + 1, (String) params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                List<Object[]> rows = new ArrayList<>();
                while (rs.next()) rows.add(new Object[]{
                    rs.getString(1), rs.getLong(2), rs.getBigDecimal(3), rs.getBigDecimal(4)
                });
                return rows;
            }
        } catch (SQLException e) {
            throw new RuntimeException("PaiementLoyerDAO.findLoyersMensuel", e);
        }
    }

    // ── Écriture ──────────────────────────────────────────────────────────

    public void save(PaiementLoyer p) {
        String sql =
            "INSERT INTO paiement_loyer(contrat_id, mois_concerne, montant_paye, date_paiement, " +
            "  mode, numero_quittance, penalite_retard) VALUES (?,?,?,?,?,?,?)";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, p.getContrat().getId());
            ps.setString(2, p.getMoisConcerne());
            ps.setBigDecimal(3, p.getMontantPaye());
            ps.setDate(4, p.getDatePaiement() != null
                ? Date.valueOf(p.getDatePaiement()) : Date.valueOf(java.time.LocalDate.now()));
            ps.setString(5, p.getMode() != null ? p.getMode().name() : null);
            ps.setString(6, p.getNumeroQuittance());
            ps.setBigDecimal(7, p.getPenaliteRetard() != null
                ? p.getPenaliteRetard() : java.math.BigDecimal.ZERO);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) p.setId(keys.getLong(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("PaiementLoyerDAO.save", e);
        }
    }

    public void delete(Long id) {
        String sql = "DELETE FROM paiement_loyer WHERE id = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("PaiementLoyerDAO.delete id=" + id, e);
        }
    }
}
