package com.tilematch.ui;

import com.tilematch.assets.AssetManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Dialog untuk memeriksa daftar nama file gambar PNG yang digunakan oleh prototype
 * serta status pemuatan aset (PNG eksternal vs placeholder).
 */
public class AssetStatusDialog extends JDialog {
    private final AssetManager assetManager;
    private final Runnable onAssetsReloaded;
    private final JPanel listContainer = new JPanel();

    public AssetStatusDialog(JFrame owner, AssetManager assetManager, Runnable onAssetsReloaded) {
        super(owner, "Panduan & Status Aset Gambar", true);
        this.assetManager = assetManager;
        this.onAssetsReloaded = onAssetsReloaded;

        setSize(620, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(ThemePalette.CREAM);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 4, 20));

        JLabel title = new JLabel("Penamaan & Status Aset Tile Match");
        title.setFont(ThemePalette.FONT_HEADING);
        title.setForeground(ThemePalette.INK_DARK);

        Path assetsRoot = AssetManager.resolveAssetsRoot();
        JLabel subtitle = new JLabel(
            "<html>Taruh file PNG transparan Anda ke folder: <b>" + assetsRoot + "</b><br>"
                + "Ukuran rekomendasi tile: <b>256x256 px</b> (PNG transparan). Background: <b>1280x800 px</b> (opsional).</html>"
        );
        subtitle.setFont(ThemePalette.FONT_BODY);
        subtitle.setForeground(ThemePalette.INK_MUTED);

        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);
        add(header, BorderLayout.NORTH);

        listContainer.setLayout(new GridBagLayout());
        listContainer.setBackground(ThemePalette.CREAM);
        listContainer.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

        JScrollPane scroll = new JScrollPane(listContainer);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(ThemePalette.CREAM);
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 14, 6, 14));

        RoundedButton openFolderBtn = new RoundedButton(
            "Buka Folder Assets",
            ThemePalette.POWDER_BLUE,
            new Color(0x9FBAD0),
            ThemePalette.INK_DARK
        );
        openFolderBtn.addActionListener(e -> openAssetsFolder());

        RoundedButton reloadBtn = new RoundedButton(
            "Muat Ulang Aset",
            ThemePalette.SAGE_GREEN,
            ThemePalette.ACCENT_SAGE_DARK,
            ThemePalette.INK_DARK
        );
        reloadBtn.addActionListener(e -> {
            assetManager.reloadAllAssets();
            refreshRows();
            if (onAssetsReloaded != null) {
                onAssetsReloaded.run();
            }
        });

        RoundedButton closeBtn = new RoundedButton(
            "Tutup",
            ThemePalette.SOFT_PINK,
            ThemePalette.ACCENT_ROSE_DARK,
            ThemePalette.INK_DARK
        );
        closeBtn.addActionListener(e -> dispose());

        footer.add(openFolderBtn);
        footer.add(reloadBtn);
        footer.add(closeBtn);
        add(footer, BorderLayout.SOUTH);

        refreshRows();
    }

    private void refreshRows() {
        listContainer.removeAll();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(4, 0, 4, 0);

        for (Map.Entry<String, Boolean> entry : assetManager.getAssetStatusReport().entrySet()) {
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setBackground(new Color(255, 252, 247));
            row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemePalette.CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
            row.setPreferredSize(new Dimension(540, 38));

            JLabel pathLabel = new JLabel(entry.getKey());
            pathLabel.setFont(new java.awt.Font("Consolas", java.awt.Font.PLAIN, 12));
            pathLabel.setForeground(ThemePalette.INK_DARK);

            boolean loaded = entry.getValue();
            JLabel statusLabel = new JLabel(loaded ? "PNG Terpasang" : "Placeholder Aktif");
            statusLabel.setFont(ThemePalette.FONT_SMALL);
            statusLabel.setOpaque(true);
            statusLabel.setBorder(BorderFactory.createEmptyBorder(3, 9, 3, 9));
            if (loaded) {
                statusLabel.setBackground(ThemePalette.SAGE_GREEN);
                statusLabel.setForeground(new Color(0x2F5E39));
            } else {
                statusLabel.setBackground(ThemePalette.BUTTER_YELLOW);
                statusLabel.setForeground(new Color(0x7C5A18));
            }

            row.add(pathLabel, BorderLayout.CENTER);
            row.add(statusLabel, BorderLayout.EAST);
            listContainer.add(row, gbc);
            gbc.gridy++;
        }

        listContainer.revalidate();
        listContainer.repaint();
    }

    private void openAssetsFolder() {
        Path root = AssetManager.resolveAssetsRoot();
        try {
            Files.createDirectories(root.resolve("tiles"));
            Files.createDirectories(root.resolve("backgrounds"));
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(root.toFile());
            }
        } catch (IOException ignored) {
        }
    }
}
