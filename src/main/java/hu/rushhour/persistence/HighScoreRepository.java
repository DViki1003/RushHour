package hu.rushhour.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

public class HighScoreRepository {
    private final String jdbcUrl;

    public HighScoreRepository(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
        initTable();
    }

    private void initTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS high_scores (
                    player_name VARCHAR(100) PRIMARY KEY,
                    wins INT NOT NULL
                )
                """;
        try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Adatbázis inicializálási hiba", e);
        }
    }

    public void recordWin(String playerName) {
        String mergeSql = """
                MERGE INTO high_scores (player_name, wins)
                KEY (player_name)
                VALUES (?, COALESCE((SELECT wins FROM high_scores WHERE player_name = ?), 0) + 1)
                """;
        try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
             PreparedStatement ps = conn.prepareStatement(mergeSql)) {
            ps.setString(1, playerName);
            ps.setString(2, playerName);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Győzelem mentése sikertelen", e);
        }
    }

    public Map<String, Integer> getTopScores() {
        Map<String, Integer> scores = new LinkedHashMap<>();
        String query = "SELECT player_name, wins FROM high_scores ORDER BY wins DESC, player_name ASC";
        try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                scores.put(rs.getString("player_name"), rs.getInt("wins"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("High score lekérdezése sikertelen", e);
        }
        return scores;
    }
}