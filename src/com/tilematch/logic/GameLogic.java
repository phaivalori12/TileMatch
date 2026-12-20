package tilematch.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import tilematch.model.Tile;

public class GameLogic {
    public static final String[] FLOWER_TYPES = {
        "cherry_blossom",
        "daisy",
        "hydrangea",
        "lavender",
        "lotus",
        "rose",
        "sunflower",
        "tulip"
    };

    private ArrayList<Tile> tiles = new ArrayList<>();
    private Tile selectedTile = null;

    private String currentMode = "Garden Pavilion";
    private int score = 0;
    private int combo = 0;
    private int remainingPairs = 0;
    private int totalSeconds = 240;
    private int hintCount = 3;
    private int shuffleCount = 3;

    public void initGame(String modeName) {
        this.currentMode = modeName;
        this.tiles.clear();
        this.selectedTile = null;
        this.score = 0;
        this.combo = 0;
        this.hintCount = 3;
        this.shuffleCount = 3;

        // 1. Tentukan posisi (row, col, layer) dan waktu berdasarkan mode
        ArrayList<int[]> positions = new ArrayList<>();

        switch (modeName) {
            case "Quick Meadow":
                totalSeconds = 180; // 03:00
                addLayerPositions(positions, 0, 0, 3, 0, 3); // 4x4 = 16
                addLayerPositions(positions, 1, 1, 2, 0, 3); // 2x4 = 8 (Total 24)
                break;

            case "Bloom Terrace":
                totalSeconds = 320; // 05:20
                addLayerPositions(positions, 0, 0, 3, 0, 7); // 4x8 = 32
                addLayerPositions(positions, 1, 0, 3, 1, 6); // 4x6 = 24
                addLayerPositions(positions, 2, 1, 2, 3, 4); // 2x2 = 4
                addLayerPositions(positions, 3, 1, 2, 3, 4); // 2x2 = 4 (Total 64)
                break;

            default: // Garden Pavilion
                this.currentMode = "Garden Pavilion";
                totalSeconds = 240; // 04:00
                addLayerPositions(positions, 0, 0, 3, 0, 5); // 4x6 = 24
                addLayerPositions(positions, 1, 0, 3, 1, 4); // 4x4 = 16
                addLayerPositions(positions, 2, 1, 2, 1, 4); // 2x4 = 8 (Total 48)
                break;
        }

        // 2. Buat semua objek Tile terlebih dahulu
        int totalTiles = positions.size();
        remainingPairs = totalTiles / 2;

        for (int i = 0; i < totalTiles; i++) {
            int[] pos = positions.get(i);
            tiles.add(new Tile(i, "", pos[0], pos[1], pos[2]));
        }

        // 3. Siapkan daftar bunga untuk tiap pasangan lalu acak
        ArrayList<String> pairFlowers = new ArrayList<>();
        for (int i = 0; i < remainingPairs; i++) {
            pairFlowers.add(FLOWER_TYPES[i % FLOWER_TYPES.length]);
        }
        Collections.shuffle(pairFlowers);

        // 4. Isi bunga dengan simulasi mundur (dijamin bisa menang)
        assignWithRetry(tiles, pairFlowers);
    }

    private void addLayerPositions(ArrayList<int[]> positions, int layer, int rStart, int rEnd, int cStart, int cEnd) {
        for (int r = rStart; r <= rEnd; r++) {
            for (int c = cStart; c <= cEnd; c++) {
                positions.add(new int[]{r, c, layer});
            }
        }
    }

    /**
     * Satu percobaan pembagian bunga dengan simulasi mundur:
     * ambil 2 tile yang sama-sama terbuka, beri bunga yang sama, "angkat" secara virtual, ulangi.
     * Mengembalikan null jika berhasil, atau daftar tile yang terkunci jika buntu di tengah jalan.
     */
    private ArrayList<Tile> tryAssign(ArrayList<Tile> targets, ArrayList<String> pairFlowers, boolean preferHighLayer) {
        ArrayList<Tile> stuck = null;

        for (String flower : pairFlowers) {
            ArrayList<Tile> accessible = new ArrayList<>();
            for (Tile t : targets) {
                if (!t.isMatched() && isTileAccessible(t)) {
                    accessible.add(t);
                }
            }

            if (accessible.size() < 2) {
                stuck = new ArrayList<>();
                for (Tile t : targets) {
                    if (!t.isMatched()) {
                        stuck.add(t);
                    }
                }
                break;
            }

            Collections.shuffle(accessible);
            if (preferHighLayer) {
                // Tile di layer atas diambil dulu karena merekalah yang menutupi tile lain
                accessible.sort((x, y) -> Integer.compare(y.getLayer(), x.getLayer()));
            }

            Tile a = accessible.get(0);
            Tile b = accessible.get(1);
            a.setFlowerType(flower);
            b.setFlowerType(flower);
            a.setMatched(true); // pengangkatan virtual
            b.setMatched(true);
        }

        // Kembalikan status: semua tile target aktif lagi
        for (Tile t : targets) {
            t.setMatched(false);
        }
        return stuck;
    }

    /**
     * Mencoba beberapa kali. Satu kali gagal belum berarti susunan mustahil,
     * bisa jadi cuma urutan pasangan yang kurang beruntung.
     * Mengembalikan null jika berhasil, atau tile terkunci paling sedikit jika semua percobaan gagal.
     */
    private ArrayList<Tile> assignWithRetry(ArrayList<Tile> targets, ArrayList<String> pairFlowers) {
        ArrayList<Tile> best = null;
        for (int attempt = 0; attempt < 60; attempt++) {
            ArrayList<Tile> stuck = tryAssign(targets, pairFlowers, attempt % 2 == 0);
            if (stuck == null) {
                return null;
            }
            if (best == null || stuck.size() < best.size()) {
                best = stuck;
            }
        }
        return best;
    }

    /**
     * Hanya tile yang terkunci permanen yang dipindah: ke baris kosong di layer 0.
     * Tile lain tidak disentuh, jadi susunan berlapis papan tetap.
     */
    private void relocateStuck(ArrayList<Tile> stuck, ArrayList<Tile> active) {
        HashSet<Integer> usedRows = new HashSet<>();
        for (Tile t : active) {
            if (!stuck.contains(t)) {
                usedRows.add(t.getRow());
            }
        }

        int row = 0;
        int col = 0;
        for (Tile t : stuck) {
            while (usedRows.contains(row)) {
                row++;
            }
            t.setPosition(row, col, 0);
            col++;
            if (col >= 8) {
                col = 0;
                row++;
            }
        }
    }

    /**
     * Aturan aksesibilitas tile (inspirasi Mahjong Solitaire):
     * 1. Tidak boleh tertutup oleh tile lain di atasnya (layer + 1).
     * 2. Sisi kiri (col - 1) ATAU sisi kanan (col + 1) pada layer yang sama harus kosong.
     */
    public boolean isTileAccessible(Tile tile) {
        if (tile == null || tile.isMatched()) {
            return false;
        }

        boolean hasTop = false;
        boolean hasLeft = false;
        boolean hasRight = false;

        for (Tile other : tiles) {
            if (other.isMatched() || other.getId() == tile.getId()) {
                continue;
            }
            if (other.getRow() == tile.getRow() && other.getCol() == tile.getCol() && other.getLayer() == tile.getLayer() + 1) {
                hasTop = true;
                break;
            }
            if (other.getLayer() == tile.getLayer() && other.getRow() == tile.getRow()) {
                if (other.getCol() == tile.getCol() - 1) {
                    hasLeft = true;
                } else if (other.getCol() == tile.getCol() + 1) {
                    hasRight = true;
                }
            }
        }

        if (hasTop) {
            return false;
        }
        return !hasLeft || !hasRight;
    }

    /**
     * Memproses klik pada sebuah tile.
     * Mengembalikan status: "IGNORED", "SELECTED", "DESELECTED", "MATCH", atau "MISMATCH".
     */
    public String selectTile(Tile clicked) {
        if (!isTileAccessible(clicked)) {
            return "IGNORED";
        }

        // Klik tile yang sama -> batalkan pilihan
        if (selectedTile != null && selectedTile.getId() == clicked.getId()) {
            selectedTile.setSelected(false);
            selectedTile = null;
            return "DESELECTED";
        }

        // Pilihan pertama
        if (selectedTile == null) {
            selectedTile = clicked;
            selectedTile.setSelected(true);
            return "SELECTED";
        }

        // Pilihan kedua: cek apakah bunganya sama
        if (selectedTile.getFlowerType().equals(clicked.getFlowerType())) {
            selectedTile.setSelected(false);
            selectedTile.setMatched(true);
            clicked.setMatched(true);
            selectedTile = null;

            combo++;
            score += 100 + (combo - 1) * 20;
            remainingPairs--;
            return "MATCH";
        } else {
            selectedTile.setSelected(false);
            selectedTile = null;
            combo = 0;
            return "MISMATCH";
        }
    }

    /**
     * Mencari sepasang tile yang bisa dicocokkan untuk fitur Hint.
     */
    public Tile[] useHint() {
        if (hintCount <= 0) {
            return null;
        }
        Tile[] pair = findValidPair();
        if (pair != null) {
            hintCount--;
        }
        return pair;
    }

    public Tile[] findValidPair() {
        ArrayList<Tile> accessible = new ArrayList<>();
        for (Tile t : tiles) {
            if (isTileAccessible(t)) {
                accessible.add(t);
            }
        }

        for (int i = 0; i < accessible.size(); i++) {
            for (int j = i + 1; j < accessible.size(); j++) {
                Tile a = accessible.get(i);
                Tile b = accessible.get(j);
                if (a.getFlowerType().equals(b.getFlowerType())) {
                    return new Tile[]{a, b};
                }
            }
        }
        return null;
    }

    /**
     * Shuffle yang menjamin papan bisa diselesaikan.
     * 1. Bunga tile tersisa dibagi ulang dengan simulasi mundur.
     * 2. Jika susunan posisinya mustahil (misal dua tile bertumpuk di petak yang sama),
     *    tile tersisa disusun ulang datar, lalu bunganya dibagi lagi.
     */
    public boolean useShuffle() {
        if (shuffleCount <= 0 || remainingPairs <= 0) {
            return false;
        }
        if (selectedTile != null) {
            selectedTile.setSelected(false);
            selectedTile = null;
        }

        ArrayList<Tile> active = new ArrayList<>();
        HashMap<String, Integer> flowerCount = new HashMap<>();
        for (Tile t : tiles) {
            if (!t.isMatched()) {
                active.add(t);
                flowerCount.merge(t.getFlowerType(), 1, Integer::sum);
            }
        }

        // Daftar pasangan bunga yang masih tersisa
        ArrayList<String> pairFlowers = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : flowerCount.entrySet()) {
            for (int i = 0; i < entry.getValue() / 2; i++) {
                pairFlowers.add(entry.getKey());
            }
        }
        Collections.shuffle(pairFlowers);

        // Cadangan bunga lama, untuk jaga-jaga kalau semua usaha gagal
        String[] backup = new String[active.size()];
        for (int i = 0; i < active.size(); i++) {
            backup[i] = active.get(i).getFlowerType();
        }

        ArrayList<Tile> stuck = assignWithRetry(active, pairFlowers);

        // Hanya jika ada tile yang benar-benar terkunci, pindahkan tile itu saja
        int round = 0;
        while (stuck != null && round < 5) {
            relocateStuck(stuck, active);
            stuck = assignWithRetry(active, pairFlowers);
            round++;
        }

        if (stuck != null) {
            for (int i = 0; i < active.size(); i++) {
                active.get(i).setFlowerType(backup[i]);
            }
        }

        shuffleCount--;
        return true;
    }

    public boolean isWin() {
        return remainingPairs <= 0;
    }

    public ArrayList<Tile> getTiles() {
        return tiles;
    }

    public String getCurrentMode() {
        return currentMode;
    }

    public int getScore() {
        return score;
    }

    public int getCombo() {
        return combo;
    }

    public int getRemainingPairs() {
        return remainingPairs;
    }

    public int getTotalSeconds() {
        return totalSeconds;
    }

    public int getHintCount() {
        return hintCount;
    }

    public int getShuffleCount() {
        return shuffleCount;
    }
}