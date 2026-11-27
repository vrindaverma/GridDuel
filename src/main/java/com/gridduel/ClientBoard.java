
package com.gridduel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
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

    // Match history table
    private DefaultTableModel historyModel;
    private JTable historyTable;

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
            new GridLayout(4, 1, 5, 5)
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

        // Match History button
        JButton historyButton = new JButton("MATCH HISTORY");

        historyButton.setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        historyButton.addActionListener(e -> {

            historyModel.setRowCount(0);

            network.sendMessage("HISTORY");

            JOptionPane.showMessageDialog(
                this,
                "Requesting match history from Host...",
                "Match History",
                JOptionPane.INFORMATION_MESSAGE
            );
        });

        bottomPanel.add(turnLabel);
        bottomPanel.add(scoreLabel);
        bottomPanel.add(newGameButton);
        bottomPanel.add(historyButton);

        add(bottomPanel, BorderLayout.SOUTH);

        // Match history table
        historyModel = new DefaultTableModel(
            new String[]{
                "Match No.",
                "Player X",
                "Player O",
                "Result",
                "Date and Time"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(historyModel);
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

            turnLabel.setText("Waiting for server...");

            return;
        }

        if (message.equals("HISTORY_START")) {

            historyModel.setRowCount(0);

            return;
        }

        if (message.startsWith("HISTORY_ITEM:")) {

            String data = message.substring(13);

            String[] fields = data.split("\\|", -1);

            if (fields.length == 4) {

                historyModel.addRow(new Object[]{
                    historyModel.getRowCount() + 1,
                    fields[0],
                    fields[1],
                    fields[2],
                    fields[3]
                });
            }

            return;
        }

        if (message.equals("HISTORY_END")) {

            showMatchHistory();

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

    // Display match history
    private void showMatchHistory() {

        JScrollPane scrollPane = new JScrollPane(historyTable);

        scrollPane.setPreferredSize(
            new Dimension(650, 250)
        );

        JOptionPane.showMessageDialog(
            this,
            scrollPane,
            "GridDuel - Match History",
            JOptionPane.PLAIN_MESSAGE
        );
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
