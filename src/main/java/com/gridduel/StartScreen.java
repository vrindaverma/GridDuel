
package com.gridduel;

import javax.swing.*;
import java.awt.*;

public class StartScreen extends JFrame {

    public StartScreen() {

        setTitle("GridDuel");
        setSize(550, 650);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Application icon
        java.net.URL iconURL =
                StartScreen.class.getResource("/gridduel-icon.png");

        if (iconURL != null) {
            setIconImage(new ImageIcon(iconURL).getImage());
        }

        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(new Color(15, 20, 40));

        // Logo
        java.net.URL logoURL =
                StartScreen.class.getResource("/gridduel-logo.png");

        if (logoURL != null) {

            ImageIcon logo = new ImageIcon(logoURL);

            Image scaledImage = logo.getImage().getScaledInstance(
                    350, 230, Image.SCALE_SMOOTH
            );

            JLabel logoLabel = new JLabel(
                    new ImageIcon(scaledImage),
                    SwingConstants.CENTER
            );

            mainPanel.add(logoLabel, BorderLayout.NORTH);

        } else {

            JLabel heading = new JLabel(
                    "GRID DUEL",
                    SwingConstants.CENTER
            );

            heading.setFont(new Font("Arial", Font.BOLD, 38));
            heading.setForeground(Color.WHITE);

            mainPanel.add(heading, BorderLayout.NORTH);
        }

        // Button panel
        JPanel buttonPanel = new JPanel();

        buttonPanel.setLayout(
                new GridLayout(3, 1, 15, 15)
        );

        buttonPanel.setBackground(new Color(15, 20, 40));
        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 100, 80, 100)
        );

        JButton hostButton = createButton("HOST GAME");
        JButton joinButton = createButton("JOIN GAME");
        JButton exitButton = createButton("EXIT");

        buttonPanel.add(hostButton);
        buttonPanel.add(joinButton);
        buttonPanel.add(exitButton);

        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Host Game action
        hostButton.addActionListener(e -> {

            dispose();

            SwingUtilities.invokeLater(() -> {
                GridDuel.main(new String[0]);
            });
        });

        // Join Game action
        joinButton.addActionListener(e -> {

            dispose();

            SwingUtilities.invokeLater(() -> {
                ClientTest.main(new String[0]);
            });
        });

        // Exit action
        exitButton.addActionListener(e -> {
            System.exit(0);
        });
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 20));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(30, 100, 180));

        button.setFocusPainted(false);
        button.setBorder(
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new StartScreen().setVisible(true);
        });
    }
}
