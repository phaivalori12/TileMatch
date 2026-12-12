package com.tilematch.model;

/**
 * Listener untuk memisahkan logika permainan (model) dari antarmuka GUI (view).
 */
public interface GameEventListener {
    void onBoardUpdated();

    void onScoreUpdated(int score, int combo, int remainingPairs);

    void onTimerUpdated(int remainingSeconds, int totalSeconds);

    void onGameStateChanged(GameState newState, String reason);

    void onMatchAttempted(AbstractTile first, AbstractTile second, boolean matched);

    void onStatusMessage(String message);
}
