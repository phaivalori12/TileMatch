package tilematch.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import tilematch.database.DatabaseConnection;
import tilematch.model.Player;

public class PlayerDAO {

    // Menyimpan player baru ke database
    public boolean registerPlayer(Player player) throws SQLException {
        String sql = "INSERT INTO player (player_name, password) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setString(1, player.getPlayerName());
            st.setString(2, player.getPassword());
            return st.executeUpdate() > 0;
        }
    }

    // Mengecek apakah username sudah dipakai
    public boolean isUsernameTaken(String playerName) throws SQLException {
        String sql = "SELECT player_id FROM player WHERE player_name = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setString(1, playerName);
            try (ResultSet rs = st.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Login: mengembalikan Player jika username & password cocok, null jika tidak
    public Player loginPlayer(String playerName, String password) throws SQLException {
        String sql = "SELECT player_id, player_name, password FROM player "
                   + "WHERE player_name = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setString(1, playerName);
            st.setString(2, password);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    return new Player(
                        rs.getInt("player_id"),
                        rs.getString("player_name"),
                        rs.getString("password")
                    );
                }
            }
        }
        return null;
    }
}