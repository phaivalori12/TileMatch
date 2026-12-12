package com.tilematch.thread;

import com.tilematch.model.GameEngine;
import com.tilematch.model.GameState;

import javax.swing.SwingUtilities;

/**
 * Worker thread untuk menjalankan countdown timer di luar Event Dispatch Thread (EDT),
 * lalu memperbarui engine dan GUI secara aman melalui SwingUtilities.invokeLater.
 */
public class GameTimerThread implements Runnable {
    private final GameEngine engine;
    private final Object pauseLock = new Object();

    private Thread workerThread;
    private volatile boolean running;

    public GameTimerThread(GameEngine engine) {
        this.engine = engine;
    }

    public synchronized void start() {
        if (running) {
            return;
        }
        running = true;
        workerThread = new Thread(this, "TileMatch-TimerThread");
        workerThread.setDaemon(true);
        workerThread.start();
    }

    public synchronized void stop() {
        running = false;
        wakeUp();
        if (workerThread != null) {
            workerThread.interrupt();
        }
    }

    public void wakeUp() {
        synchronized (pauseLock) {
            pauseLock.notifyAll();
        }
    }

    @Override
    public void run() {
        long lastTickTime = System.currentTimeMillis();
        while (running) {
            try {
                if (engine.getGameState() != GameState.PLAYING) {
                    synchronized (pauseLock) {
                        if (running && engine.getGameState() != GameState.PLAYING) {
                            pauseLock.wait(250);
                        }
                    }
                    lastTickTime = System.currentTimeMillis();
                    continue;
                }

                Thread.sleep(200);
                long now = System.currentTimeMillis();
                if (now - lastTickTime >= 1000) {
                    lastTickTime += 1000;
                    SwingUtilities.invokeLater(engine::tickSecond);
                }
            } catch (InterruptedException e) {
                if (!running) {
                    break;
                }
            }
        }
    }
}
