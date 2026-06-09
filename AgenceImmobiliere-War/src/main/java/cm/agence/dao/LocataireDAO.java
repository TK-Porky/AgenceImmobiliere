package cm.agence.dao;

import cm.agence.entity.Locataire;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LocataireDAO extends GenericDAO {

    private static final String SELECT_ALL =
        "SELECT id, nom, prenom, telephone, email, num_piece, profession, caution_versee " +
        "FROM locataire ";

    // ── Mapper ──────────────────────────────────────────────────────────
    private Locataire map(ResultSet rs) throws SQLException {
        Locataire l = new Locataire();
        l.setId(rs.getLong("id"));
        l.setNom(rs.getString("nom"));
        l.setPrenom(rs.getString("prenom"));
        l.setTelephone(rs.getString("telephone"));
        l.setEmail(rs.getString("email"));
        l.setNumPiece(rs.getString("num_piece"));
        l.setProfession(rs.getString("profession"));
        l.setCautionVersee(rs.getBigDecimal("caution_versee"));
        return l;
    }

    // ── Lecture ──────────────────────────────────────────────────────────

    public List<Locataire> findAll() {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_ALL + "ORDER BY nom, prenom");
             ResultSet rs = ps.executeQuery()) {
            List<Locataire> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("LocataireDAO.findAll", e);
        }
    }

    public Locataire findById(Long id) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_ALL + "WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("LocataireDAO.findById id=" + id, e);
        }
    }

    public Locataire findByNumPiece(String numPiece) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_ALL + "WHERE num_piece = ?")) {
            ps.setString(1, numPiece);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("LocataireDAO.findByNumPiece", e);
        }
    }

    public Locataire findByEmail(String email) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_ALL + "WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("LocataireDAO.findByEmail", e);
        }
    }

    public List<Locataire> findLocatairesActifs() {
        String sql =
            "SELECT DISTINCT l.id, l.nom, l.prenom, l.telephone, l.email, " +
            "       l.num_piece, l.profession, l.caution_versee " +
            "FROM locataire l " +
            "JOIN contrat_bail c ON l.id = c.locataire_id " +
            "WHERE c.statut = 'ACTIF' ORDER BY l.nom, l.prenom";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Locataire> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("LocataireDAO.findLocatairesActifs", e);
        }
    }

    /** findAll + liste des contrats de chaque locataire. */
    public List<Locataire> findAllWithContrats() {
        String sql =
            "SELECT l.id l_id, l.nom l_nom, l.prenom l_prenom, l.telephone l_tel, " +
            "       l.email l_email, l.num_piece l_num, l.profession, l.caution_versee, " +
            "       c.id c_id, c.statut c_statut " +
            "FROM locataire l " +
            "LEFT JOIN contrat_bail c ON c.locataire_id = l.id " +
            "ORDER BY l.nom, l.prenom";
        java.util.Map<Long, Locataire> map = new java.util.LinkedHashMap<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                long lid = rs.getLong("l_id");
                Locataire l = map.computeIfAbsent(lid, k -> {
                    try {
                        Locataire loc = new Locataire();
                        loc.setId(lid);
                        loc.setNom(rs.getString("l_nom"));
                        loc.setPrenom(rs.getString("l_prenom"));
                        loc.setTelephone(rs.getString("l_tel"));
                        loc.setEmail(rs.getString("l_email"));
                        loc.setNumPiece(rs.getString("l_num"));
                        loc.setProfession(rs.getString("profession"));
                        loc.setCautionVersee(rs.getBigDecimal("caution_versee"));
                        return loc;
                    } catch (SQLException ex) { throw new RuntimeException(ex); }
                });
                long cId = rs.getLong("c_id");
                if (cId > 0) {
                    cm.agence.entity.ContratBail cb = new cm.agence.entity.ContratBail();
                    cb.setId(cId);
                    String statut = rs.getString("c_statut");
                    if (statut != null) cb.setStatut(cm.agence.enums.StatutContrat.valueOf(statut));
                    cb.setLocataire(l);
                    l.getContrats().add(cb);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("LocataireDAO.findAllWithContrats", e);
        }
        return new ArrayList<>(map.values());
    }

    // ── Écriture ──────────────────────────────────────────────────────────

    public void save(Locataire l) {
        String sql =
            "INSERT INTO locataire(nom, prenom, telephone, email, num_piece, profession, caution_versee) " +
            "VALUES (?,?,?,?,?,?,?)";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, l.getNom());
            ps.setString(2, l.getPrenom());
            ps.setString(3, l.getTelephone());
            ps.setString(4, l.getEmail());
            ps.setString(5, l.getNumPiece());
            ps.setString(6, l.getProfession());
            ps.setBigDecimal(7, l.getCautionVersee() != null ? l.getCautionVersee() : java.math.BigDecimal.ZERO);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) l.setId(keys.getLong(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("LocataireDAO.save", e);
        }
    }

    public void update(Locataire l) {
        String sql =
            "UPDATE locataire SET nom=?, prenom=?, telephone=?, email=?, " +
            "  num_piece=?, profession=?, caution_versee=? WHERE id=?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, l.getNom());
            ps.setString(2, l.getPrenom());
            ps.setString(3, l.getTelephone());
            ps.setString(4, l.getEmail());
            ps.setString(5, l.getNumPiece());
            ps.setString(6, l.getProfession());
            ps.setBigDecimal(7, l.getCautionVersee() != null ? l.getCautionVersee() : java.math.BigDecimal.ZERO);
            ps.setLong(8, l.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("LocataireDAO.update id=" + l.getId(), e);
        }
    }

    public void delete(Long id) {
        String sql = "DELETE FROM locataire WHERE id = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("LocataireDAO.delete id=" + id, e);
        }
    }
}
