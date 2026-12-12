package com.tilematch.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Inti logika permainan Tile Match (terpisah sepenuhnya dari komponen Swing).
 */
public class GameEngine {
    private static final int BASE_MATCH_SCORE = 100;
    private static final int COMBO_BONUS_STEP = 25;
    private static final int DEFAULT_HINTS = 3;
    private static final int DEFAULT_SHUFFLES = 3;

    private final List<AbstractTile> tiles = new ArrayList<>();
    private final List<GameEventListener> listeners = new CopyOnWriteArrayList<>();
    private final Random random = new Random();

    private BoardLayout currentLayout = BoardLayout.CLASSIC_GARDEN;
    private GameState gameState = GameState.MENU;
    private AbstractTile selectedTile;

    private int score;
    private int combo;
    private int maxCombo;
    private int moves;
    private int remainingSeconds;
    private int totalSeconds;
    private int hintsLeft;
    private int shufflesLeft;

    public void addListener(GameEventListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(GameEventListener listener) {
        listeners.remove(listener);
    }

    public synchronized void startNewGame(BoardLayout layout) {
        this.currentLayout = layout;
        this.selectedTile = null;
        this.score = 0;
        this.combo = 0;
        this.maxCombo = 0;
        this.moves = 0;
        this.totalSeconds = layout.getTimeLimitSeconds();
        this.remainingSeconds = this.totalSeconds;
        this.hintsLeft = DEFAULT_HINTS;
        this.shufflesLeft = DEFAULT_SHUFFLES;

        generateSolvableBoard(layout);
        this.gameState = GameState.PLAYING;

        notifyBoardUpdated();
        notifyScoreUpdated();
        notifyTimerUpdated();
        notifyStateChanged(GameState.PLAYING, "Permainan dimulai");
        notifyStatus("Pilih dua tile bunga yang sama dan bebas.");
    }

    public synchronized void restartGame() {
        startNewGame(currentLayout);
    }

    public synchronized void pauseGame() {
        if (gameState == GameState.PLAYING) {
            gameState = GameState.PAUSED;
            notifyStateChanged(GameState.PAUSED, "Permainan dijeda");
        }
    }

    public synchronized void resumeGame() {
        if (gameState == GameState.PAUSED) {
            gameState = GameState.PLAYING;
            notifyStateChanged(GameState.PLAYING, "Permainan dilanjutkan");
        }
    }

    public synchronized void returnToMenu() {
        gameState = GameState.MENU;
        selectedTile = null;
        notifyStateChanged(GameState.MENU, "Kembali ke menu utama");
    }

    public synchronized void tickSecond() {
        if (gameState != GameState.PLAYING) {
            return;
        }
        if (remainingSeconds > 0) {
            remainingSeconds--;
            notifyTimerUpdated();
        }
        if (remainingSeconds <= 0) {
            gameState = GameState.GAME_OVER;
            selectedTile = null;
            notifyStateChanged(GameState.GAME_OVER, "Waktu habis!");
            notifyBoardUpdated();
        }
    }

    public synchronized void selectTile(AbstractTile tile) {
        if (gameState != GameState.PLAYING || tile == null || tile.isMatched()) {
            return;
        }

        clearHints();

        if (!isTileFree(tile)) {
            notifyStatus("Tile ini masih terkunci oleh tile di atas atau di kedua sisinya.");
            return;
        }

        if (selectedTile == null) {
            selectedTile = tile;
            tile.setSelected(true);
            notifyBoardUpdated();
            notifyStatus("Dipilih: " + tile.getDisplayName() + ". Cari pasangannya!");
            return;
        }

        if (selectedTile == tile) {
            selectedTile.setSelected(false);
            selectedTile = null;
            notifyBoardUpdated();
            notifyStatus("Pilihan dibatalkan.");
            return;
        }

        AbstractTile first = selectedTile;
        first.setSelected(false);
        selectedTile = null;
        moves++;

        if (first.matches(tile)) {
            first.setMatched(true);
            tile.setMatched(true);
            combo++;
            if (combo > maxCombo) {
                maxCombo = combo;
            }
            int gained = BASE_MATCH_SCORE + Math.max(0, combo - 1) * COMBO_BONUS_STEP;
            score += gained;

            notifyMatchAttempted(first, tile, true);
            notifyBoardUpdated();
            notifyScoreUpdated();
            notifyStatus("Cocok! +" + gained + " poin" + (combo > 1 ? " (Combo x" + combo + ")" : ""));

            checkPostMatchConditions();
        } else {
            combo = 0;
            notifyMatchAttempted(first, tile, false);
            notifyBoardUpdated();
            notifyScoreUpdated();
            notifyStatus("Belum cocok — coba pasangan bunga yang lain.");
        }
    }

    public synchronized boolean useHint() {
        if (gameState != GameState.PLAYING || hintsLeft <= 0) {
            return false;
        }

        clearHints();
        AbstractTile[] pair = findFirstValidPair();
        if (pair == null) {
            notifyStatus("Tidak ada pasangan bebas saat ini. Coba gunakan Shuffle!");
            return false;
        }

        hintsLeft--;
        pair[0].setHinted(true);
        pair[1].setHinted(true);
        notifyBoardUpdated();
        notifyStatus("Hint: Coba cocokkan kedua " + pair[0].getDisplayName() + " yang disorot.");
        return true;
    }

    public synchronized boolean shuffleRemainingTiles() {
        if (gameState != GameState.PLAYING || shufflesLeft <= 0) {
            return false;
        }

        List<FlowerTile> remaining = new ArrayList<>();
        List<FlowerType> types = new ArrayList<>();
        for (AbstractTile t : tiles) {
            if (!t.isMatched() && t instanceof FlowerTile ft) {
                remaining.add(ft);
                types.add(ft.getFlowerType());
            }
        }

        if (remaining.size() < 2 || getFreeTiles().size() < 2) {
            return false;
        }

        clearHints();
        if (selectedTile != null) {
            selectedTile.setSelected(false);
            selectedTile = null;
        }

        for (int attempt = 0; attempt < 30; attempt++) {
            Collections.shuffle(types, random);
            for (int i = 0; i < remaining.size(); i++) {
                remaining.get(i).setFlowerType(types.get(i));
            }
            if (findFirstValidPair() != null) {
                break;
            }
        }

        if (findFirstValidPair() == null) {
            ensureAtLeastOneFreePair(remaining);
        }

        shufflesLeft--;
        combo = 0;
        notifyBoardUpdated();
        notifyScoreUpdated();
        notifyStatus("Posisi bunga diacak ulang! Sisa shuffle: " + shufflesLeft);
        return true;
    }

    public synchronized boolean isTileFree(AbstractTile target) {
        if (target == null || target.isMatched()) {
            return false;
        }
        return isSlotFree(target, tiles);
    }

    public synchronized List<AbstractTile> getTilesInRenderOrder() {
        List<AbstractTile> ordered = new ArrayList<>(tiles);
        ordered.sort(
            Comparator.comparingInt(AbstractTile::getLayer)
                .thenComparingInt(AbstractTile::getRow)
                .thenComparingInt(AbstractTile::getCol)
        );
        return ordered;
    }

    public synchronized int getRemainingPairs() {
        int active = 0;
        for (AbstractTile tile : tiles) {
            if (!tile.isMatched()) {
                active++;
            }
        }
        return active / 2;
    }

    public synchronized int getOpenMatchingPairsCount() {
        List<AbstractTile> freeTiles = getFreeTiles();
        int count = 0;
        for (int i = 0; i < freeTiles.size(); i++) {
            for (int j = i + 1; j < freeTiles.size(); j++) {
                if (freeTiles.get(i).matches(freeTiles.get(j))) {
                    count++;
                }
            }
        }
        return count;
    }

    public BoardLayout getCurrentLayout() {
        return currentLayout;
    }

    public synchronized GameState getGameState() {
        return gameState;
    }

    public synchronized int getScore() {
        return score;
    }

    public synchronized int getCombo() {
        return combo;
    }

    public synchronized int getMaxCombo() {
        return maxCombo;
    }

    public synchronized int getMoves() {
        return moves;
    }

    public synchronized int getRemainingSeconds() {
        return remainingSeconds;
    }

    public synchronized int getTotalSeconds() {
        return totalSeconds;
    }

    public synchronized int getHintsLeft() {
        return hintsLeft;
    }

    public synchronized int getShufflesLeft() {
        return shufflesLeft;
    }

    private void checkPostMatchConditions() {
        if (getRemainingPairs() == 0) {
            int timeBonus = remainingSeconds * 5;
            score += timeBonus;
            gameState = GameState.WON;
            notifyScoreUpdated();
            notifyStateChanged(
                GameState.WON,
                "Semua bunga berhasil dicocokkan! Bonus waktu: +" + timeBonus
            );
            return;
        }

        if (findFirstValidPair() == null) {
            if (getFreeTiles().size() >= 2 && shufflesLeft > 0) {
                notifyStatus("Tidak ada pasangan bebas! Tekan tombol Shuffle (sisa " + shufflesLeft + ").");
            } else {
                gameState = GameState.GAME_OVER;
                notifyStateChanged(GameState.GAME_OVER, "Tidak ada langkah valid tersisa.");
            }
        }
    }

    private void ensureAtLeastOneFreePair(List<FlowerTile> remaining) {
        List<AbstractTile> free = getFreeTiles();
        if (free.size() < 2) {
            return;
        }
        FlowerTile firstFree = (FlowerTile) free.get(0);
        FlowerTile secondFree = (FlowerTile) free.get(1);
        FlowerType targetType = firstFree.getFlowerType();

        for (FlowerTile candidate : remaining) {
            if (candidate != firstFree && candidate != secondFree && candidate.getFlowerType() == targetType) {
                FlowerType old = secondFree.getFlowerType();
                secondFree.setFlowerType(targetType);
                candidate.setFlowerType(old);
                return;
            }
        }
    }

    private List<AbstractTile> getFreeTiles() {
        List<AbstractTile> free = new ArrayList<>();
        for (AbstractTile tile : tiles) {
            if (isTileFree(tile)) {
                free.add(tile);
            }
        }
        return free;
    }

    private AbstractTile[] findFirstValidPair() {
        List<AbstractTile> free = getFreeTiles();
        for (int i = 0; i < free.size(); i++) {
            for (int j = i + 1; j < free.size(); j++) {
                if (free.get(i).matches(free.get(j))) {
                    return new AbstractTile[]{free.get(i), free.get(j)};
                }
            }
        }
        return null;
    }

    private void clearHints() {
        for (AbstractTile tile : tiles) {
            tile.setHinted(false);
        }
    }

    private void generateSolvableBoard(BoardLayout layout) {
        tiles.clear();
        List<BoardSlot> slots = layout.createSlots();
        int pairCount = slots.size() / 2;

        List<FlowerType> pool = createBalancedPairPool(pairCount, layout.getFlowerVarietyCount());

        // Bangun papan secara terbalik: simulasikan mengambil dua slot bebas hingga kosong
        // sehingga dijamin selalu ada urutan penyelesaian dari kondisi awal.
        for (int attempt = 0; attempt < 25; attempt++) {
            List<FlowerTile> simTiles = new ArrayList<>(slots.size());
            for (int i = 0; i < slots.size(); i++) {
                BoardSlot s = slots.get(i);
                simTiles.add(new FlowerTile(i + 1, s.row(), s.col(), s.layer(), FlowerType.CHERRY_BLOSSOM));
            }

            Collections.shuffle(pool, random);
            boolean success = true;
            for (int p = 0; p < pairCount; p++) {
                List<FlowerTile> free = new ArrayList<>();
                for (FlowerTile ft : simTiles) {
                    if (!ft.isMatched() && isSlotFree(ft, simTiles)) {
                        free.add(ft);
                    }
                }
                if (free.size() < 2) {
                    success = false;
                    break;
                }
                Collections.shuffle(free, random);
                FlowerTile a = free.get(0);
                FlowerTile b = free.get(1);
                FlowerType type = pool.get(p);
                a.setFlowerType(type);
                b.setFlowerType(type);
                a.setMatched(true);
                b.setMatched(true);
            }

            if (success) {
                for (FlowerTile ft : simTiles) {
                    ft.setMatched(false);
                    tiles.add(ft);
                }
                return;
            }
        }

        // Fallback jika simulasi gagal: acak langsung lalu pastikan ada pasangan terbuka
        List<FlowerType> flat = new ArrayList<>(slots.size());
        for (FlowerType type : pool) {
            flat.add(type);
            flat.add(type);
        }
        Collections.shuffle(flat, random);
        for (int i = 0; i < slots.size(); i++) {
            BoardSlot s = slots.get(i);
            tiles.add(new FlowerTile(i + 1, s.row(), s.col(), s.layer(), flat.get(i)));
        }
    }

    private List<FlowerType> createBalancedPairPool(int pairCount, int varietyCount) {
        FlowerType[] allTypes = FlowerType.values();
        int count = Math.min(varietyCount, allTypes.length);
        List<FlowerType> pool = new ArrayList<>(pairCount);
        for (int i = 0; i < pairCount; i++) {
            pool.add(allTypes[i % count]);
        }
        return pool;
    }

    private static boolean isSlotFree(AbstractTile target, List<? extends AbstractTile> board) {
        if (target.isMatched()) {
            return false;
        }
        boolean leftBlocked = false;
        boolean rightBlocked = false;

        for (AbstractTile other : board) {
            if (other == target || other.isMatched()) {
                continue;
            }
            if (other.getLayer() > target.getLayer() && target.overlapsFootprint(other)) {
                return false;
            }
            if (other.getLayer() == target.getLayer() && Math.abs(other.getRow() - target.getRow()) < 2) {
                if (other.getCol() == target.getCol() - 2) {
                    leftBlocked = true;
                } else if (other.getCol() == target.getCol() + 2) {
                    rightBlocked = true;
                }
            }
        }
        return !leftBlocked || !rightBlocked;
    }

    private void notifyBoardUpdated() {
        for (GameEventListener listener : listeners) {
            listener.onBoardUpdated();
        }
    }

    private void notifyScoreUpdated() {
        int remaining = getRemainingPairs();
        for (GameEventListener listener : listeners) {
            listener.onScoreUpdated(score, combo, remaining);
        }
    }

    private void notifyTimerUpdated() {
        for (GameEventListener listener : listeners) {
            listener.onTimerUpdated(remainingSeconds, totalSeconds);
        }
    }

    private void notifyStateChanged(GameState newState, String reason) {
        for (GameEventListener listener : listeners) {
            listener.onGameStateChanged(newState, reason);
        }
    }

    private void notifyMatchAttempted(AbstractTile first, AbstractTile second, boolean matched) {
        for (GameEventListener listener : listeners) {
            listener.onMatchAttempted(first, second, matched);
        }
    }

    private void notifyStatus(String message) {
        for (GameEventListener listener : listeners) {
            listener.onStatusMessage(message);
        }
    }
}
