
package com.gridduel;

import javax.swing.*;
import java.awt.*;

public class GameBoard extends JPanel {

    private JButton[] cells = new JButton[9];

    private JButton historyButton;

    private GameServerManager server;

    private int scoreX = 0;
    private int scoreO = 0;
    private int draws = 0;

    private JLabel turnLabel;
    private JLabel scoreLabel;

    // Controls whether Host X is allowed to make a move
    private boolean hostCanMove = false;

    public GameBoard(GameServerManager server) {

        this.server = server;

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(20, 30, 48));

        // Heading
        ImageIcon logo = new ImageIcon(
            getClass().getResource("/gridduel-logo.png")
        );

        Image scaledImage = logo.getImage().getScaledInstance(
            250, 167, Image.SCALE_SMOOTH
        );

        JLabel heading = new JLabel(
            new ImageIcon(scaledImage),
            SwingConstants.CENTER
        );

        add(heading, BorderLayout.NORTH);

        // Game board
        JPanel boardPanel = new JPanel();

        boardPanel.setLayout(
            new GridLayout(3, 3, 8, 8)
        );

        boardPanel.setBackground(new Color(20, 30, 48));

        for (int i = 0; i < 9; i++) {

            final int index = i;

            cells[i] = new JButton("");

            cells[i].setFont(
                new Font("Arial", Font.BOLD, 55)
            );

            cells[i].setFocusPainted(false);

            cells[i].setBackground(
                new Color(45, 65, 90)
            );

            cells[i].setForeground(Color.WHITE);

            // Keep buttons visually enabled
            cells[i].setEnabled(true);

            cells[i].addActionListener(e -> {
                makeMove(index);
            });

            boardPanel.add(cells[i]);
        }

        add(boardPanel, BorderLayout.CENTER);

        // Bottom panel
        JPanel bottomPanel = new JPanel();

        bottomPanel.setLayout(
            new GridLayout(4, 1, 5, 5)
        );

        bottomPanel.setBackground(
            new Color(20, 30, 48)
        );

        // Turn label
        turnLabel = new JLabel(
            "Waiting for Player O...",
            SwingConstants.CENTER
        );

        turnLabel.setFont(
            new Font("Arial", Font.BOLD, 20)
        );

        turnLabel.setForeground(Color.WHITE);

        // Score label
        scoreLabel = new JLabel(
            "X: 0     O: 0     Draws: 0",
            SwingConstants.CENTER
        );

        scoreLabel.setForeground(Color.WHITE);

        scoreLabel.setFont(
            new Font("Arial", Font.PLAIN, 17)
        );

        // New Game button
        JButton newGameButton = new JButton("NEW GAME");

        newGameButton.addActionListener(e -> resetBoard());

        // Match History button
        historyButton = new JButton("MATCH HISTORY");

        historyButton.setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        historyButton.setBackground(
            new Color(50, 65, 85)
        );

        historyButton.setForeground(Color.WHITE);

        historyButton.setFocusPainted(false);

        historyButton.addActionListener(e -> {

            new MatchHistoryWindow(
                server.getHistoryManager()
            );

        });

        // Add components
        bottomPanel.add(turnLabel);
        bottomPanel.add(scoreLabel);
        bottomPanel.add(newGameButton);
        bottomPanel.add(historyButton);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    // Control whether Host is allowed to make a move
    private void setBoardEnabled(boolean enabled) {

        hostCanMove = enabled;

        // Keep all buttons visually enabled
        for (JButton cell : cells) {
            cell.setEnabled(true);
        }
    }

    // Player X makes a move
    private void makeMove(int index) {

        if (!hostCanMove) {
            return;
        }

        if (!server.isRunning() || !server.isClientConnected()) {

            turnLabel.setText(
                "Waiting for Player O to connect!"
            );

            setBoardEnabled(false);

            return;
        }

        server.processHostMove(index);
    }

    // Display board received from server
    public void updateBoard(String boardText) {

        if (boardText.length() != 9) {
            return;
        }

        for (int i = 0; i < 9; i++) {

            char symbol = boardText.charAt(i);

            if (symbol == '-') {

                cells[i].setText("");

            } else {

                cells[i].setText(
                    String.valueOf(symbol)
                );
            }

            if (symbol == 'X') {

                cells[i].setForeground(
                    new Color(80, 180, 255)
                );

            } else if (symbol == 'O') {

                cells[i].setForeground(
                    new Color(255, 170, 80)
                );
            }
        }
    }

    // Update current turn
    public void updateTurn(char player) {

        if (!server.isRunning() || !server.isClientConnected()) {

            turnLabel.setText("Waiting for Player O...");

            setBoardEnabled(false);

            return;
        }

        turnLabel.setText(
            "Player " + player + "'s Turn"
        );

        // Host can play only during X's turn
        setBoardEnabled(player == 'X');
    }

    // Display winner
    public void showWinner(char player) {

        setBoardEnabled(false);

        if (player == 'X') {

            scoreX++;

        } else {

            scoreO++;
        }

        turnLabel.setText(
            "Player " + player + " Wins!"
        );

        updateScore();
    }

    // Display draw
    public void showDraw() {

        setBoardEnabled(false);

        draws++;

        turnLabel.setText("Game Draw!");

        updateScore();
    }

    // Update score
    private void updateScore() {

        scoreLabel.setText(
            "X: " + scoreX +
            "     O: " + scoreO +
            "     Draws: " + draws
        );
    }

    // Host requests or accepts a rematch
    private void resetBoard() {

        boolean requested = server.requestHostRematch();

        if (requested) {

            setBoardEnabled(false);

            turnLabel.setText(
                "Rematch requested. Waiting for Player O..."
            );

        } else {

            turnLabel.setText(
                "Finish the game first!"
            );
        }
    }

    // Notify Host when Player O requests a rematch
    public void showClientRematchRequested() {

        turnLabel.setText(
            "Player O requested a rematch! Click NEW GAME to accept."
        );
    }

    // Reset Host GUI when rematch is accepted
    public void resetBoardFromServer() {

        hostCanMove = false;

        for (JButton cell : cells) {

            cell.setText("");
            cell.setEnabled(true);
        }

        turnLabel.setText("Starting new game...");
    }

    // Handle opponent disconnection
    public void showOpponentDisconnected() {

        hostCanMove = false;

        turnLabel.setText(
            "Player O disconnected!"
        );

        // Keep buttons visually enabled
        for (JButton cell : cells) {
            cell.setEnabled(true);
        }
    }
}
