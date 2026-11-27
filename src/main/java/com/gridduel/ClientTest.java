
package com.gridduel;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class ClientTest {

    public static void main(String[] args) {

        // Ask for Host IP address
        String hostIP = JOptionPane.showInputDialog(
                null,
                "Enter Host IP Address:",
                "Join GridDuel",
                JOptionPane.QUESTION_MESSAGE
        );

        if (hostIP == null || hostIP.trim().isEmpty()) {
            return;
        }

        final String serverIP = hostIP.trim();

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Grid Duel - Player O");

            java.net.URL iconURL =
                    ClientTest.class.getResource("/gridduel-icon.png");

            if (iconURL != null) {
                frame.setIconImage(new ImageIcon(iconURL).getImage());
            }

            frame.setSize(550, 650);
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);

            final ClientBoard[] board = new ClientBoard[1];

            NetworkManager network = new NetworkManager(
                new MessageListener() {

                    @Override
                    public void onMessageReceived(String message) {

                        System.out.println("Server: " + message);

                        if (board[0] != null) {
                            board[0].processServerMessage(message);
                        }
                    }

                    @Override
                    public void onConnectionLost() {

                        System.out.println("Connection lost!");

                        if (board[0] != null) {
                            board[0].connectionLost();
                        }
                    }
                }
            );

            board[0] = new ClientBoard(network);

            frame.add(board[0]);

            frame.setDefaultCloseOperation(
                    JFrame.DO_NOTHING_ON_CLOSE
            );

            frame.addWindowListener(new WindowAdapter() {

                @Override
                public void windowClosing(WindowEvent e) {

                    network.closeConnection();
                    frame.dispose();

                    System.out.println(
                            "Player O closed the application."
                    );
                }
            });

            frame.setVisible(true);

            // Connect to Host
            new Thread(() -> {

                try {

                    network.connect(serverIP, 5000);

                    SwingUtilities.invokeLater(() -> {
                        board[0].processServerMessage("TURN:X");
                    });

                } catch (Exception e) {

                    SwingUtilities.invokeLater(() -> {
                        board[0].connectionLost();
                    });

                    System.out.println(
                            "Connection error: " + e.getMessage()
                    );
                }

            }, "GridDuel-Connect-Thread").start();
        });
    }
}
