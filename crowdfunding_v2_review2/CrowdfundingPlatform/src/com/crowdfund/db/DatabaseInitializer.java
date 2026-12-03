package com.crowdfund.db;

import com.crowdfund.exception.DataAccessException;
import com.crowdfund.service.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Prepares the database at start-up: creates the tables (with keys,
 * constraints and indexes), and seeds the default admin (with a HASHED
 * password) and the default settings.
 *
 * <p>The SQL is written so it works on both MySQL and the embedded H2
 * database. It mirrors {@code sql/schema.sql}, which is used for MySQL.</p>
 */
public class DatabaseInitializer {

    private DatabaseInitializer() {
        // utility class
    }

    public static void ensureSchema() throws DataAccessException {
        String[] tables = {
                "CREATE TABLE IF NOT EXISTS users ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "name VARCHAR(100) NOT NULL, "
                        + "email VARCHAR(150) NOT NULL UNIQUE, "
                        + "password VARCHAR(200) NOT NULL, "
                        + "role VARCHAR(20) NOT NULL)",
                "CREATE TABLE IF NOT EXISTS campaigns ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "title VARCHAR(150) NOT NULL, "
                        + "description VARCHAR(500) NOT NULL, "
                        + "goal_amount DECIMAL(12,2) NOT NULL, "
                        + "raised_amount DECIMAL(12,2) NOT NULL DEFAULT 0, "
                        + "creator_email VARCHAR(150) NOT NULL, "
                        + "status VARCHAR(20) NOT NULL DEFAULT 'PENDING')",
                "CREATE TABLE IF NOT EXISTS contributions ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "campaign_id INT NOT NULL, "
                        + "contributor_email VARCHAR(150) NOT NULL, "
                        + "amount DECIMAL(12,2) NOT NULL, "
                        + "contrib_date VARCHAR(20) NOT NULL, "
                        + "CONSTRAINT fk_contribution_campaign "
                        + "FOREIGN KEY (campaign_id) REFERENCES campaigns(id))",
                "CREATE TABLE IF NOT EXISTS campaign_updates ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "campaign_id INT NOT NULL, "
                        + "message VARCHAR(500) NOT NULL, "
                        + "CONSTRAINT fk_update_campaign "
                        + "FOREIGN KEY (campaign_id) REFERENCES campaigns(id))",
                "CREATE TABLE IF NOT EXISTS settings ("
                        + "setting_key VARCHAR(100) PRIMARY KEY, "
                        + "setting_value VARCHAR(200))",
                "CREATE TABLE IF NOT EXISTS activity_log ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "message VARCHAR(300) NOT NULL)"
        };

        String[] indexes = {
                "CREATE INDEX idx_campaigns_creator ON campaigns (creator_email)",
                "CREATE INDEX idx_campaigns_status ON campaigns (status)",
                "CREATE INDEX idx_contributions_campaign ON contributions (campaign_id)",
                "CREATE INDEX idx_contributions_contributor ON contributions (contributor_email)"
        };

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement()) {

            for (String sql : tables) {
                statement.execute(sql);
            }
            for (String sql : indexes) {
                createIndexQuietly(statement, sql);
            }

            if (isEmpty(statement, "users")) {
                try (PreparedStatement insert = connection.prepareStatement(
                        "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)")) {
                    insert.setString(1, "Platform Admin");
                    insert.setString(2, "admin@crowd.com");
                    insert.setString(3, PasswordUtil.hash("admin123"));
                    insert.setString(4, "Admin");
                    insert.executeUpdate();
                }
            }

            if (isEmpty(statement, "settings")) {
                statement.execute("INSERT INTO settings (setting_key, setting_value) "
                        + "VALUES ('Allow New Campaigns', 'yes')");
                statement.execute("INSERT INTO settings (setting_key, setting_value) "
                        + "VALUES ('Currency', 'INR')");
                statement.execute("INSERT INTO settings (setting_key, setting_value) "
                        + "VALUES ('Platform Name', 'CrowdFund')");
            }

        } catch (SQLException e) {
            throw new DataAccessException("Could not prepare the database: " + e.getMessage(), e);
        }
    }

    /** Create an index, ignoring the error if it already exists. */
    private static void createIndexQuietly(Statement statement, String sql) {
        try {
            statement.execute(sql);
        } catch (SQLException ignored) {
            // the index already exists - that is fine
        }
    }

    private static boolean isEmpty(Statement statement, String table) throws SQLException {
        try (ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return result.next() && result.getInt(1) == 0;
        }
    }
}
