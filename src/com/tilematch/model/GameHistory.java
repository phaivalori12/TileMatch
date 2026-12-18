package tilematch.model;

import java.time.LocalDateTime;

public class GameHistory {
    private int historyId;
    private int playerId;
    private String playerName; // hanya terisi pada query leaderboard
    private String difficulty;
    private int score;
    private int timeUsed;      // dalam detik
    private LocalDateTime playedAt;

    // Untuk menyimpan hasil permainan baru
    public GameHistory(int playerId, String difficulty, int score, int timeUsed) {
        this.playerId = playerId;
        this.difficulty = difficulty;
        this.score = score;
        this.timeUsed = timeUsed;
    }

    // Untuk data yang dibaca dari database
    public GameHistory(int historyId, int playerId, String playerName, String difficulty,
                       int score, int timeUsed, LocalDateTime playedAt) {
        this.historyId = historyId;
        this.playerId = playerId;
        this.playerName = playerName;
        this.difficulty = difficulty;
        this.score = score;
        this.timeUsed = timeUsed;
        this.playedAt = playedAt;
    }

    public int getHistoryId() { return historyId; }
    public int getPlayerId() { return playerId; }
    public String getPlayerName() { return playerName; }
    public String getDifficulty() { return difficulty; }
    public int getScore() { return score; }
    public int getTimeUsed() { return timeUsed; }
    public LocalDateTime getPlayedAt() { return playedAt; }
}