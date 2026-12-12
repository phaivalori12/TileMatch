package com.tilematch.ui;

import com.tilematch.assets.AssetManager;
import com.tilematch.model.BoardLayout;
import com.tilematch.model.GameEngine;
import com.tilematch.thread.GameTimerThread;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Jendela utama aplikasi Tile Match yang mengatur navigasi antarhalaman dengan CardLayout.
 */
public class MainFrame extends JFrame {
    private static final String CARD_MENU = "MENU";
    private static final String CARD_GAME = "GAME";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel rootContainer = new JPanel(cardLayout);

    private final GameEngine engine;
    private final AssetManager assetManager;
    private final GameTimerThread timerThread;

    private final MainMenuPanel menuPanel;
    private final GameScreenPanel gamePanel;

    public MainFrame() {
        super("Tile Match — Floral Puzzle Game (Prototype)");
        this.engine = new GameEngine();
        this.assetManager = AssetManager.getInstance();
        this.timerThread = new GameTimerThread(engine);

        this.menuPanel = new MainMenuPanel(
            assetManager,
            this::startLayoutGame,
            this::openHowToPlay,
            this::openAssetStatus
        );
        this.gamePanel = new GameScreenPanel(
            engine,
            assetManager,
            this::showMenu,
            this::openAssetStatus,
            timerThread::wakeUp
        );

        rootContainer.add(menuPanel, CARD_MENU);
        rootContainer.add(gamePanel, CARD_GAME);
        setContentPane(rootContainer);

        setMinimumSize(new Dimension(920, 660));
        setSize(1060, 740);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                timerThread.stop();
                dispose();
                System.exit(0);
            }
        });

        timerThread.start();
        showMenu();
    }

    private void startLayoutGame(BoardLayout layout) {
        engine.startNewGame(layout);
        timerThread.wakeUp();
        menuPanel.onScreenHidden();
        gamePanel.onScreenShown();
        cardLayout.show(rootContainer, CARD_GAME);
    }

    private void showMenu() {
        gamePanel.onScreenHidden();
        menuPanel.onScreenShown();
        cardLayout.show(rootContainer, CARD_MENU);
    }

    private void openHowToPlay() {
        new HowToPlayDialog(this).setVisible(true);
    }

    private void openAssetStatus() {
        new AssetStatusDialog(this, assetManager, () -> {
            menuPanel.refreshPreviews();
            gamePanel.refreshAfterAssetReload();
        }).setVisible(true);
    }
}
