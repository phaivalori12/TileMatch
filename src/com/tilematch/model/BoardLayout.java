package com.tilematch.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Definisi tata letak papan berlapis 2.5D yang terinspirasi dari Mahjong Solitaire.
 */
public enum BoardLayout {
    QUICK_MEADOW(
        "Quick Meadow",
        "24 Tiles • 2 Layers • Cocok untuk pemanasan",
        6,
        180
    ),
    CLASSIC_GARDEN(
        "Garden Pavilion",
        "48 Tiles • 3 Layers • Taman simetris klasik",
        8,
        240
    ),
    BLOOM_TERRACE(
        "Bloom Terrace",
        "64 Tiles • 4 Layers • Tantangan bertingkat",
        8,
        320
    );

    private final String title;
    private final String subtitle;
    private final int flowerVarietyCount;
    private final int timeLimitSeconds;

    BoardLayout(String title, String subtitle, int flowerVarietyCount, int timeLimitSeconds) {
        this.title = title;
        this.subtitle = subtitle;
        this.flowerVarietyCount = flowerVarietyCount;
        this.timeLimitSeconds = timeLimitSeconds;
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public int getFlowerVarietyCount() {
        return flowerVarietyCount;
    }

    public int getTimeLimitSeconds() {
        return timeLimitSeconds;
    }

    public List<BoardSlot> createSlots() {
        List<BoardSlot> slots = new ArrayList<>();
        switch (this) {
            case QUICK_MEADOW -> {
                for (int r : new int[]{0, 2, 4, 6}) {
                    for (int c : new int[]{0, 2, 4, 6, 8}) {
                        slots.add(new BoardSlot(r, c, 0));
                    }
                }
                for (int r : new int[]{2, 4}) {
                    for (int c : new int[]{3, 5}) {
                        slots.add(new BoardSlot(r, c, 1));
                    }
                }
            }
            case CLASSIC_GARDEN -> {
                for (int r : new int[]{0, 2, 4, 6, 8}) {
                    for (int c : new int[]{2, 4, 6, 8, 10, 12}) {
                        slots.add(new BoardSlot(r, c, 0));
                    }
                }
                slots.add(new BoardSlot(4, 0, 0));
                slots.add(new BoardSlot(4, 14, 0));

                for (int r : new int[]{2, 4, 6}) {
                    for (int c : new int[]{4, 6, 8, 10}) {
                        slots.add(new BoardSlot(r, c, 1));
                    }
                }
                for (int r : new int[]{3, 5}) {
                    for (int c : new int[]{6, 8}) {
                        slots.add(new BoardSlot(r, c, 2));
                    }
                }
            }
            case BLOOM_TERRACE -> {
                for (int r : new int[]{0, 2, 4, 6, 8, 10}) {
                    for (int c : new int[]{2, 4, 6, 8, 10, 12}) {
                        slots.add(new BoardSlot(r, c, 0));
                    }
                }
                for (int r : new int[]{4, 6}) {
                    slots.add(new BoardSlot(r, 0, 0));
                    slots.add(new BoardSlot(r, 14, 0));
                }

                for (int r : new int[]{2, 4, 6, 8}) {
                    for (int c : new int[]{4, 6, 8, 10}) {
                        slots.add(new BoardSlot(r, c, 1));
                    }
                }
                for (int r : new int[]{4, 6}) {
                    for (int c : new int[]{5, 7, 9}) {
                        slots.add(new BoardSlot(r, c, 2));
                    }
                }
                slots.add(new BoardSlot(5, 6, 3));
                slots.add(new BoardSlot(5, 8, 3));
            }
        }
        return Collections.unmodifiableList(slots);
    }
}
