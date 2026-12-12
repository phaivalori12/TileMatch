package com.tilematch;

import com.tilematch.assets.AssetManager;
import com.tilematch.model.AbstractTile;
import com.tilematch.model.BoardLayout;
import com.tilematch.model.FlowerType;
import com.tilematch.model.GameEngine;
import com.tilematch.model.GameState;
import com.tilematch.ui.GameScreenPanel;
import com.tilematch.ui.MainMenuPanel;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Pengujian otomatis logika core gameplay, pemuatan aset placeholder, dan rendering panel Swing.
 */
public class PrototypeVerificationTest {
    public static void main(String[] args) {
        verifyAssetManager();
        verifyAllLayoutsPlayableToWin();
        verifyBlockedAndMismatchRules();
        verifySwingPanelRendering();
        System.out.println("ALL PROTOTYPE VERIFICATION CHECKS PASSED.");
    }

    private static void verifyAssetManager() {
        AssetManager manager = AssetManager.getInstance();
        for (FlowerType type : FlowerType.values()) {
            BufferedImage img = manager.getTileImage(type);
            assertTrue(img != null && img.getWidth() > 0 && img.getHeight() > 0,
                "Placeholder image missing for " + type);
        }
        assertTrue(manager.getAssetStatusReport().size() == 10, "Expected 10 asset entries in report");
    }

    private static void verifyAllLayoutsPlayableToWin() {
        for (BoardLayout layout : BoardLayout.values()) {
            GameEngine engine = new GameEngine();
            engine.startNewGame(layout);
            assertTrue(engine.getGameState() == GameState.PLAYING, "State should be PLAYING for " + layout);
            int expectedPairs = layout.createSlots().size() / 2;
            assertTrue(engine.getRemainingPairs() == expectedPairs, "Pair count mismatch for " + layout);
            assertTrue(engine.getOpenMatchingPairsCount() >= 1, "Initial board must have at least 1 open pair");

            int guard = 0;
            while (engine.getGameState() == GameState.PLAYING && guard < 200) {
                guard++;
                if (engine.getOpenMatchingPairsCount() == 0) {
                    boolean shuffled = engine.shuffleRemainingTiles();
                    assertTrue(shuffled, "Shuffle should succeed when needed for " + layout);
                }
                List<AbstractTile> free = engine.getTilesInRenderOrder().stream()
                    .filter(engine::isTileFree)
                    .sorted((a, b) -> Integer.compare(b.getLayer(), a.getLayer()))
                    .toList();
                boolean matchedOne = false;
                outer:
                for (int i = 0; i < free.size(); i++) {
                    for (int j = i + 1; j < free.size(); j++) {
                        if (free.get(i).matches(free.get(j))) {
                            engine.selectTile(free.get(i));
                            engine.selectTile(free.get(j));
                            matchedOne = true;
                            break outer;
                        }
                    }
                }
                assertTrue(matchedOne, "Expected a valid matching pair on board for " + layout);
            }

            assertTrue(engine.getGameState() == GameState.WON, "Layout " + layout + " should reach WON state");
            assertTrue(engine.getRemainingPairs() == 0, "Remaining pairs must be 0 after win");
            assertTrue(engine.getScore() > 0, "Score must be positive after winning");
        }
    }

    private static void verifyBlockedAndMismatchRules() {
        GameEngine engine = new GameEngine();
        engine.startNewGame(BoardLayout.CLASSIC_GARDEN);

        AbstractTile blockedTile = engine.getTilesInRenderOrder().stream()
            .filter(t -> !engine.isTileFree(t))
            .findFirst()
            .orElse(null);
        assertTrue(blockedTile != null, "Classic garden must have at least one blocked tile initially");
        engine.selectTile(blockedTile);
        assertTrue(!blockedTile.isSelected(), "Blocked tile must not become selected");

        engine.pauseGame();
        assertTrue(engine.getGameState() == GameState.PAUSED, "State should be PAUSED");
        engine.resumeGame();
        assertTrue(engine.getGameState() == GameState.PLAYING, "State should return to PLAYING");
    }

    private static void verifySwingPanelRendering() {
        AssetManager assets = AssetManager.getInstance();
        GameEngine engine = new GameEngine();

        MainMenuPanel menu = new MainMenuPanel(assets, layout -> {}, () -> {}, () -> {});
        menu.setSize(1060, 740);
        menu.doLayout();
        BufferedImage menuCanvas = new BufferedImage(1060, 740, BufferedImage.TYPE_INT_ARGB);
        Graphics2D mg = menuCanvas.createGraphics();
        menu.paint(mg);
        mg.dispose();

        GameScreenPanel game = new GameScreenPanel(engine, assets, () -> {}, () -> {}, () -> {});
        engine.startNewGame(BoardLayout.CLASSIC_GARDEN);
        game.setSize(1060, 740);
        game.doLayout();
        BufferedImage gameCanvas = new BufferedImage(1060, 740, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gg = gameCanvas.createGraphics();
        game.paint(gg);
        gg.dispose();
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
