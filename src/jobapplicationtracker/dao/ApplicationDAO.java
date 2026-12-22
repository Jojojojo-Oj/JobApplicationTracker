package jobapplicationtracker.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import jobapplicationtracker.config.DBConnection;
import jobapplicationtracker.model.Application;

/**
 * All database work for the applications table.
 * Every method throws SQLException; the UI decides how to show the error.
 */
public class ApplicationDAO {

    private static final String SELECT_WITH_COMPANY
            = "SELECT a.id, a.company_id, c.name AS company_name, a.role, a.application_date,"
            + " a.status, a.job_url, a.notes, a.updated_at"
            + " FROM applications a JOIN companies c ON c.id = a.company_id"
            + " ORDER BY a.application_date DESC, a.id DESC";

    /** All applications, newest first. */
    public List<Application> findAll() throws SQLException {
        return query(SELECT_WITH_COMPANY, 0);
    }

    /** The latest few applications (for the dashboard's Recent table). */
    public List<Application> findRecent(int limit) throws SQLException {
        return query(SELECT_WITH_COMPANY + " LIMIT ?", limit);
    }

    /** Inserts the application and puts the new id on the object. */
    public Application insert(Application a) throws SQLException {
        String sql = "INSERT INTO applications (company_id, role, application_date, status, job_url, notes)"
                + " VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getCompanyId());
            ps.setString(2, a.getRole());
            ps.setDate(3, Date.valueOf(a.getApplicationDate()));
            ps.setString(4, a.getStatus());
            setNullable(ps, 5, a.getJobUrl());
            setNullable(ps, 6, a.getNotes());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    a.setId(keys.getInt(1));
                }
            }
        }
        return a;
    }

    /** updated_at changes by itself (ON UPDATE CURRENT_TIMESTAMP). */
    public void update(Application a) throws SQLException {
        String sql = "UPDATE applications SET company_id = ?, role = ?, application_date = ?,"
                + " status = ?, job_url = ?, notes = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, a.getCompanyId());
            ps.setString(2, a.getRole());
            ps.setDate(3, Date.valueOf(a.getApplicationDate()));
            ps.setString(4, a.getStatus());
            setNullable(ps, 5, a.getJobUrl());
            setNullable(ps, 6, a.getNotes());
            ps.setInt(7, a.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM applications WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** For the dashboard cards: {"Applied" -> 5, "Interviewing" -> 2, ...}. */
    public Map<String, Integer> countByStatus() throws SQLException {
        String sql = "SELECT status, COUNT(*) AS total FROM applications GROUP BY status";
        Map<String, Integer> counts = new LinkedHashMap<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(rs.getString("status"), rs.getInt("total"));
            }
        }
        return counts;
    }

    // ---------------- helpers ----------------

    private List<Application> query(String sql, int limit) throws SQLException {
        List<Application> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (limit > 0) {
                ps.setInt(1, limit);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    private Application map(ResultSet rs) throws SQLException {
        Application a = new Application();
        a.setId(rs.getInt("id"));
        a.setCompanyId(rs.getInt("company_id"));
        a.setCompanyName(rs.getString("company_name"));
        a.setRole(rs.getString("role"));
        a.setApplicationDate(rs.getDate("application_date").toLocalDate());
        a.setStatus(rs.getString("status"));
        a.setJobUrl(rs.getString("job_url"));
        a.setNotes(rs.getString("notes"));
        Timestamp updated = rs.getTimestamp("updated_at");
        a.setUpdatedAt(updated == null ? null : updated.toLocalDateTime());
        return a;
    }

    /** Empty text is stored as NULL, not as an empty string. */
    private static void setNullable(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value.trim());
        }
    }
}