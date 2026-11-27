
package com.gridduel;

import javax.swing.*;
import java.awt.*;

public class ClientBoard extends JPanel {

    private JButton[] cells = new JButton[9];

    private NetworkManager network;

    private JLabel turnLabel;
    private JLabel scoreLabel;

    private boolean myTurn = false;
    private boolean gameOver = false;

    private int scoreX = 0;
    private int scoreO = 0;
    private int draws = 0;

    public ClientBoard(NetworkManager network) {

        this.network = network;

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(20, 30, 48));

        // GridDuel Logo
        java.net.URL logoURL =
                getClass().getResource("/gridduel-logo.png");

        if (logoURL != null) {

            ImageIcon logo = new ImageIcon(logoURL);

            Image scaledImage = logo.getImage().getScaledInstance(
                250, 167, Image.SCALE_SMOOTH
            );

            JLabel heading = new JLabel(
                new ImageIcon(scaledImage),
                SwingConstants.CENTER
            );

            add(heading, BorderLayout.NORTH);

        } else {

            JLabel heading = new JLabel(
                "GRID DUEL - PLAYER O",
                SwingConstants.CENTER
            );

            heading.setFont(
                new Font("Arial", Font.BOLD, 32)
            );

            heading.setForeground(
                new Color(255, 170, 80)
            );

            add(heading, BorderLayout.NORTH);
        }

        // Game board
        JPanel boardPanel = new JPanel();

        boardPanel.setLayout(
            new GridLayout(3, 3, 8, 8)
        );

        boardPanel.setBackground(
            new Color(20, 30, 48)
        );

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

            cells[i].addActionListener(
                e -> makeMove(index)
            );

            boardPanel.add(cells[i]);
        }

        add(boardPanel, BorderLayout.CENTER);

        // Bottom panel
        JPanel bottomPanel = new JPanel();

        bottomPanel.setLayout(
            new GridLayout(3, 1, 5, 5)
        );

        bottomPanel.setBackground(
            new Color(20, 30, 48)
        );

        // Turn label
        turnLabel = new JLabel(
            "Waiting for server...",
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

        scoreLabel.setFont(
            new Font("Arial", Font.PLAIN, 17)
        );

        scoreLabel.setForeground(Color.WHITE);

        // New Game button
        JButton newGameButton = new JButton("NEW GAME");

        newGameButton.addActionListener(e -> {

            if (!gameOver) {

                turnLabel.setText(
                    "Finish the game first!"
                );

                return;
            }

            network.sendMessage("REMATCH");

            turnLabel.setText(
                "Rematch requested. Waiting for Player X..."
            );
        });

        bottomPanel.add(turnLabel);
        bottomPanel.add(scoreLabel);
        bottomPanel.add(newGameButton);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    // Player O makes a move
    private void makeMove(int index) {

        if (!myTurn || gameOver) {
            return;
        }

        if (!cells[index].getText().isEmpty()) {
            return;
        }

        network.sendMessage("MOVE:" + index);

        myTurn = false;

        turnLabel.setText("Waiting for server...");
    }

    // Process messages received from server
    public void processServerMessage(String message) {

        if (message.equals("REMATCH_REQUEST:X")) {

            turnLabel.setText(
                "Player X wants a rematch. Click NEW GAME to accept."
            );

            return;
        }

        if (message.equals("RESET")) {

            for (JButton cell : cells) {
                cell.setText("");
                cell.setEnabled(true);
            }

            gameOver = false;
            myTurn = false;

            turnLabel.setText("Player X's Turn");

            return;
        }

        if (message.startsWith("BOARD:")) {

            String boardText = message.substring(6);

            if (boardText.length() == 9) {

                for (int i = 0; i < 9; i++) {

                    char symbol = boardText.charAt(i);

                    cells[i].setText(
                        symbol == '-' ? "" : String.valueOf(symbol)
                    );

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
        }

        else if (message.startsWith("TURN:")) {

            char player = message.charAt(5);

            myTurn = (player == 'O');

            turnLabel.setText(
                "Player " + player + "'s Turn"
            );
        }

        else if (message.equals("WINNER:O")) {

            gameOver = true;
            myTurn = false;
            scoreO++;

            turnLabel.setText("Player O Wins!");

            updateScore();
        }

        else if (message.equals("WINNER:X")) {

            gameOver = true;
            myTurn = false;
            scoreX++;

            turnLabel.setText("Player X Wins!");

            updateScore();
        }

        else if (message.equals("DRAW")) {

            gameOver = true;
            myTurn = false;
            draws++;

            turnLabel.setText("Game Draw!");

            updateScore();
        }

        else if (message.startsWith("ERROR:")) {

            myTurn = false;

            turnLabel.setText(
                "Server: " + message.substring(6)
            );
        }
    }

    // Update score
    private void updateScore() {

        scoreLabel.setText(
            "X: " + scoreX +
            "     O: " + scoreO +
            "     Draws: " + draws
        );
    }

    // Handle connection loss
    public void connectionLost() {

        myTurn = false;
        gameOver = true;

        turnLabel.setText(
            "Connection to server lost!"
        );
    }
}
