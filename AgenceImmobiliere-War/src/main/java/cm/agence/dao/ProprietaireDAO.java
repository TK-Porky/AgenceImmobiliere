package cm.agence.dao;

import cm.agence.entity.BienImmobilier;
import cm.agence.entity.Proprietaire;
import cm.agence.enums.StatutBien;
import cm.agence.enums.TypeBien;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProprietaireDAO extends GenericDAO {

    // ── Mappers ────────────────────────────────────────────────────────────

    private Proprietaire map(ResultSet rs) throws SQLException {
        Proprietaire p = new Proprietaire();
        p.setId(rs.getLong("id"));
        p.setNom(rs.getString("nom"));
        p.setPrenom(rs.getString("prenom"));
        p.setTelephone(rs.getString("telephone"));
        p.setEmail(rs.getString("email"));
        p.setNumPiece(rs.getString("num_piece"));
        p.setAdresse(rs.getString("adresse"));
        return p;
    }

    // ── Lecture ────────────────────────────────────────────────────────────

    public List<Proprietaire> findAll() {
        String sql = "SELECT id, nom, prenom, telephone, email, num_piece, adresse " +
                     "FROM proprietaire ORDER BY nom, prenom";
        List<Proprietaire> list = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("ProprietaireDAO.findAll", e);
        }
        return list;
    }

    public Proprietaire findById(Long id) {
        String sql = "SELECT id, nom, prenom, telephone, email, num_piece, adresse " +
                     "FROM proprietaire WHERE id = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("ProprietaireDAO.findById id=" + id, e);
        }
    }

    /** findAll + liste des biens de chaque propriétaire (pour CSV/rapports). */
    public List<Proprietaire> findAllWithBiens() {
        String sql =
            "SELECT p.id p_id, p.nom p_nom, p.prenom p_prenom, p.telephone p_tel, " +
            "       p.email p_email, p.num_piece p_num, p.adresse p_adr, " +
            "       b.id b_id, b.reference b_ref, b.type_bien, b.adresse b_adr, " +
            "       b.loyer_mensuel_fcfa, b.statut " +
            "FROM proprietaire p " +
            "LEFT JOIN bien_immobilier b ON b.proprietaire_id = p.id " +
            "ORDER BY p.nom, p.prenom, b.reference";
        Map<Long, Proprietaire> map = new LinkedHashMap<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                long pid = rs.getLong("p_id");
                Proprietaire p = map.computeIfAbsent(pid, k -> {
                    try {
                        Proprietaire pr = new Proprietaire();
                        pr.setId(pid);
                        pr.setNom(rs.getString("p_nom"));
                        pr.setPrenom(rs.getString("p_prenom"));
                        pr.setTelephone(rs.getString("p_tel"));
                        pr.setEmail(rs.getString("p_email"));
                        pr.setNumPiece(rs.getString("p_num"));
                        pr.setAdresse(rs.getString("p_adr"));
                        return pr;
                    } catch (SQLException ex) { throw new RuntimeException(ex); }
                });
                long bId = rs.getLong("b_id");
                if (bId > 0) {
                    BienImmobilier b = new BienImmobilier();
                    b.setId(bId);
                    b.setReference(rs.getString("b_ref"));
                    String type = rs.getString("type_bien");
                    if (type != null) b.setTypeBien(TypeBien.valueOf(type));
                    b.setAdresse(rs.getString("b_adr"));
                    b.setLoyerMensuelFcfa(rs.getBigDecimal("loyer_mensuel_fcfa"));
                    String statut = rs.getString("statut");
                    if (statut != null) b.setStatut(StatutBien.valueOf(statut));
                    b.setProprietaire(p);
                    p.getBiens().add(b);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("ProprietaireDAO.findAllWithBiens", e);
        }
        return new ArrayList<>(map.values());
    }

    public Proprietaire findByEmail(String email) {
        String sql = "SELECT id, nom, prenom, telephone, email, num_piece, adresse " +
                     "FROM proprietaire WHERE email = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("ProprietaireDAO.findByEmail", e);
        }
    }

    // ── Écriture ───────────────────────────────────────────────────────────

    public void save(Proprietaire p) {
        String sql = "INSERT INTO proprietaire(nom, prenom, telephone, email, num_piece, adresse) " +
                     "VALUES (?,?,?,?,?,?)";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getPrenom());
            ps.setString(3, p.getTelephone());
            ps.setString(4, p.getEmail());
            ps.setString(5, p.getNumPiece());
            ps.setString(6, p.getAdresse());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) p.setId(keys.getLong(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("ProprietaireDAO.save", e);
        }
    }

    public void update(Proprietaire p) {
        String sql = "UPDATE proprietaire " +
                     "SET nom=?, prenom=?, telephone=?, email=?, num_piece=?, adresse=? " +
                     "WHERE id=?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getPrenom());
            ps.setString(3, p.getTelephone());
            ps.setString(4, p.getEmail());
            ps.setString(5, p.getNumPiece());
            ps.setString(6, p.getAdresse());
            ps.setLong(7, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("ProprietaireDAO.update id=" + p.getId(), e);
        }
    }

    public void delete(Long id) {
        String sql = "DELETE FROM proprietaire WHERE id = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("ProprietaireDAO.delete id=" + id, e);
        }
    }
}
