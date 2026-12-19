package tilematch.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import tilematch.database.DatabaseConnection;
import tilematch.model.GameHistory;

public class GameHistoryDAO {

    // Menyimpan hasil satu permainan
    public boolean saveGameHistory(GameHistory history) throws SQLException {
        String sql = "INSERT INTO gamehistory (player_id, difficulty, score, time_used, played_at) "
                   + "VALUES (?, ?, ?, ?, NOW())";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setInt(1, history.getPlayerId());
            st.setString(2, history.getDifficulty());
            st.setInt(3, history.getScore());
            st.setInt(4, history.getTimeUsed());
            return st.executeUpdate() > 0;
        }
    }

    // Riwayat satu pemain (terbaru di atas), difilter berdasarkan player_id
    public List<GameHistory> getHistoryByPlayer(int playerId) throws SQLException {
        String sql = "SELECT history_id, player_id, difficulty, score, time_used, played_at "
                   + "FROM gamehistory WHERE player_id = ? "
                   + "ORDER BY played_at DESC, history_id DESC";
        List<GameHistory> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setInt(1, playerId);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    list.add(new GameHistory(
                        rs.getInt("history_id"),
                        rs.getInt("player_id"),
                        null,
                        rs.getString("difficulty"),
                        rs.getInt("score"),
                        rs.getInt("time_used"),
                        toLocalDateTime(rs.getTimestamp("played_at"))
                    ));
                }
            }
        }
        return list;
    }

    // Leaderboard per mode: hanya SATU skor terbaik untuk setiap pemain.
    // Skor terbaik = skor tertinggi; jika sama, durasi tercepat; jika masih sama, yang terbaru.
    // Hasil diurutkan dengan aturan yang sama.
    public List<GameHistory> getLeaderboardByMode(String difficulty, int limit) throws SQLException {
        String sql = "SELECT gh.history_id, gh.player_id, p.player_name, gh.difficulty, "
                   + "gh.score, gh.time_used, gh.played_at "
                   + "FROM gamehistory gh JOIN player p ON gh.player_id = p.player_id "
                   + "WHERE gh.difficulty = ? "
                   + "AND NOT EXISTS ( "
                   + "  SELECT 1 FROM gamehistory b "
                   + "  WHERE b.player_id = gh.player_id AND b.difficulty = gh.difficulty "
                   + "  AND (b.score > gh.score "
                   + "    OR (b.score = gh.score AND b.time_used < gh.time_used) "
                   + "    OR (b.score = gh.score AND b.time_used = gh.time_used AND b.played_at > gh.played_at) "
                   + "    OR (b.score = gh.score AND b.time_used = gh.time_used AND b.played_at = gh.played_at "
                   + "        AND b.history_id > gh.history_id)) "
                   + ") "
                   + "ORDER BY gh.score DESC, gh.time_used ASC, gh.played_at DESC "
                   + "LIMIT ?";
        List<GameHistory> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setString(1, difficulty);
            st.setInt(2, limit);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    list.add(new GameHistory(
                        rs.getInt("history_id"),
                        rs.getInt("player_id"),
                        rs.getString("player_name"),
                        rs.getString("difficulty"),
                        rs.getInt("score"),
                        rs.getInt("time_used"),
                        toLocalDateTime(rs.getTimestamp("played_at"))
                    ));
                }
            }
        }
        return list;
    }

    private LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts != null ? ts.toLocalDateTime() : null;
    }
}