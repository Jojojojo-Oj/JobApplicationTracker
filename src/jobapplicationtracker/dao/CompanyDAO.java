package jobapplicationtracker.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import jobapplicationtracker.config.DBConnection;
import jobapplicationtracker.model.Company;

/**
 * All database work for the companies table.
 * Every method throws SQLException; the UI decides how to show the error.
 */
public class CompanyDAO {

    public List<Company> findAll() throws SQLException {
        String sql = "SELECT id, name, industry, url FROM companies ORDER BY name";
        List<Company> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Company(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("industry"),
                        rs.getString("url")));
            }
        }
        return list;
    }

    /** Inserts the company and puts the new id on the object. */
    public Company insert(Company c) throws SQLException {
        String sql = "INSERT INTO companies (name, industry, url) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getName());
            setNullable(ps, 2, c.getIndustry());
            setNullable(ps, 3, c.getUrl());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    c.setId(keys.getInt(1));
                }
            }
        }
        return c;
    }

    public void update(Company c) throws SQLException {
        String sql = "UPDATE companies SET name = ?, industry = ?, url = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            setNullable(ps, 2, c.getIndustry());
            setNullable(ps, 3, c.getUrl());
            ps.setInt(4, c.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM companies WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** True if any application points to this company (it can't be deleted then). */
    public boolean hasApplications(int companyId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM applications WHERE company_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, companyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * True if another company already uses this name (ignores upper/lower case).
     * Pass -1 as excludeId when adding, or the company's own id when editing,
     * so a company never counts as a duplicate of itself.
     */
    public boolean existsByName(String name, int excludeId) throws SQLException {
        String sql = "SELECT 1 FROM companies WHERE LOWER(name) = LOWER(?) AND id <> ? LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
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