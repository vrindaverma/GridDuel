
package com.gridduel;

import java.net.ServerSocket;
import java.net.Socket;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.SwingUtilities;

public class GameServerManager {

    private GameHistoryManager historyManager =
            new GameHistoryManager();

    private boolean recordSaved = false;

    private ServerSocket serverSocket;
    private ClientHandler clientHandler;

    private Game game = new Game();

    private volatile boolean running = false;
    private volatile boolean clientConnected = false;

    private GameBoard hostBoard;

    private boolean hostRematchRequested = false;
    private boolean clientRematchRequested = false;

    // Starting player for the next rematch
    private char nextStartingPlayer = 'O';

    // Register Host GUI
    public void setHostBoard(GameBoard hostBoard) {
        this.hostBoard = hostBoard;
    }

    // Start server
    public void startServer(int port) {

        Thread serverThread = new Thread(() -> {

            try {

                serverSocket = new ServerSocket(port);
                running = true;

                System.out.println("GridDuel Server Started!");
                System.out.println("Waiting for Player O...");

                Socket socket = serverSocket.accept();

                clientConnected = true;

                System.out.println("Player O connected!");

                clientHandler = new ClientHandler(socket, this);
                clientHandler.start();

                // Inform both players about the first turn
                updateHostTurn(game.getCurrentPlayer());

                sendMessage("TURN:" + game.getCurrentPlayer());

            } catch (IOException e) {

                if (running) {
                    System.out.println(
                        "Server error: " + e.getMessage()
                    );
                }
            }

        }, "GridDuel-Server-Thread");

        serverThread.start();
    }

    // Convert board into a nine-character message
    private String getBoardText() {

        char[] board = game.getBoard();

        StringBuilder text = new StringBuilder();

        for (char cell : board) {

            text.append(
                cell == '\0' ? '-' : cell
            );
        }

        return text.toString();
    }

    // Update Host GUI board
    private void updateHostBoard() {

        String boardText = getBoardText();

        if (hostBoard != null) {

            SwingUtilities.invokeLater(() -> {
                hostBoard.updateBoard(boardText);
            });
        }
    }

    // Update Host turn
    private void updateHostTurn(char player) {

        if (hostBoard != null) {

            SwingUtilities.invokeLater(() -> {
                hostBoard.updateTurn(player);
            });
        }
    }

    // Display winner in Host GUI
    private void updateHostWinner(char player) {

        if (hostBoard != null) {

            SwingUtilities.invokeLater(() -> {
                hostBoard.showWinner(player);
            });
        }
    }

    // Display draw in Host GUI
    private void updateHostDraw() {

        if (hostBoard != null) {

            SwingUtilities.invokeLater(() -> {
                hostBoard.showDraw();
            });
        }
    }

    // Process Player O messages
    public synchronized void processClientMessage(String message) {

        System.out.println(
            "Processing client message: " + message
        );

        try {

            // Player O requests match history
            if (message.equals("HISTORY")) {

                sendMatchHistory();

                return;
            }

            // Player O requests rematch
            if (message.equals("REMATCH")) {

                if (!game.isGameOver()) {

                    sendMessage("ERROR:GAME_NOT_OVER");

                    return;
                }

                clientRematchRequested = true;

                System.out.println(
                    "Player O requested rematch."
                );

                // Notify Host GUI
                if (hostBoard != null) {

                    SwingUtilities.invokeLater(() -> {
                        hostBoard.showClientRematchRequested();
                    });
                }

                checkRematchRequests();

                return;
            }

            // Player O makes a move
            if (message.startsWith("MOVE:")) {

                if (!clientConnected || !running) {
                    return;
                }

                int position = Integer.parseInt(
                    message.substring(5)
                );

                if (game.getCurrentPlayer() != 'O') {

                    sendMessage("ERROR:NOT_YOUR_TURN");

                    return;
                }

                boolean valid = game.makeMove(position);

                if (!valid) {

                    sendMessage("ERROR:INVALID_MOVE");

                    return;
                }

                System.out.println(
                    "Player O move accepted: " + position
                );

                String boardText = getBoardText();

                sendMessage("BOARD:" + boardText);

                updateHostBoard();

                if (game.isGameOver()) {

                    if (game.checkWinner()) {

                        sendMessage("WINNER:O");

                        updateHostWinner('O');

                        saveGameResult("Player O Wins");

                    } else {

                        sendMessage("DRAW");

                        updateHostDraw();

                        saveGameResult("Draw");
                    }

                } else {

                    sendMessage(
                        "TURN:" + game.getCurrentPlayer()
                    );

                    updateHostTurn(
                        game.getCurrentPlayer()
                    );
                }
            }

        } catch (NumberFormatException e) {

            sendMessage("ERROR:INVALID_POSITION");
        }
    }

    // Process Player X's move
    public synchronized void processHostMove(int position) {

        // X cannot move until O connects
        if (!running || !clientConnected) {

            System.out.println(
                "Waiting for Player O to connect."
            );

            return;
        }

        if (game.getCurrentPlayer() != 'X') {
            return;
        }

        boolean valid = game.makeMove(position);

        if (!valid) {
            return;
        }

        System.out.println(
            "Player X move accepted: " + position
        );

        String boardText = getBoardText();

        updateHostBoard();

        sendMessage("BOARD:" + boardText);

        if (game.isGameOver()) {

            if (game.checkWinner()) {

                sendMessage("WINNER:X");

                updateHostWinner('X');

                saveGameResult("Player X Wins");

            } else {

                sendMessage("DRAW");

                updateHostDraw();

                saveGameResult("Draw");
            }

        } else {

            sendMessage(
                "TURN:" + game.getCurrentPlayer()
            );

            updateHostTurn(
                game.getCurrentPlayer()
            );
        }
    }

    // Send message to Client
    public void sendMessage(String message) {

        if (clientHandler != null && clientConnected) {

            clientHandler.sendMessage(message);
        }
    }

    // Check server status
    public boolean isRunning() {
        return running;
    }

    // Check whether Player O is connected
    public boolean isClientConnected() {
        return clientConnected;
    }

    // Stop server
    public void stopServer() {

        running = false;
        clientConnected = false;

        try {

            if (clientHandler != null) {
                clientHandler.closeConnection();
            }

            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }

            System.out.println("Server stopped.");

        } catch (IOException e) {

            System.out.println(
                "Error stopping server."
            );
        }
    }

    // Player X requests or accepts a rematch
    public synchronized boolean requestHostRematch() {

        if (!game.isGameOver() || !clientConnected) {
            return false;
        }

        hostRematchRequested = true;

        sendMessage("REMATCH_REQUEST:X");

        System.out.println(
            "Player X requested rematch."
        );

        checkRematchRequests();

        return true;
    }

    // Check whether both players have agreed
    private synchronized void checkRematchRequests() {

        if (hostRematchRequested && clientRematchRequested) {

            // Start new game with selected player
            game.resetGame(nextStartingPlayer);

            System.out.println(
                "New game starting player: " +
                nextStartingPlayer
            );

            // Alternate starting player for next rematch
            nextStartingPlayer =
                (nextStartingPlayer == 'X') ? 'O' : 'X';

            recordSaved = false;

            hostRematchRequested = false;
            clientRematchRequested = false;

            System.out.println(
                "Rematch accepted. New game started!"
            );

            // Reset Host GUI and update its turn
            if (hostBoard != null) {

                SwingUtilities.invokeLater(() -> {

                    hostBoard.resetBoardFromServer();

                    hostBoard.updateTurn(
                        game.getCurrentPlayer()
                    );
                });
            }

            // Reset Client GUI
            sendMessage("RESET");

            // Inform Client whose turn it is
            sendMessage(
                "TURN:" + game.getCurrentPlayer()
            );
        }
    }

    // Handle Player O disconnection
    public synchronized void clientDisconnected() {

        if (!running) {
            return;
        }

        System.out.println(
            "Player O disconnected!"
        );

        clientConnected = false;
        running = false;

        try {

            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }

        } catch (IOException e) {

            System.out.println(
                "Error closing server socket."
            );
        }

        // Notify Host GUI
        if (hostBoard != null) {

            SwingUtilities.invokeLater(() -> {
                hostBoard.showOpponentDisconnected();
            });
        }
    }

    // Send match history to Player O
    private synchronized void sendMatchHistory() {

        System.out.println(
            "Sending match history to Player O..."
        );

        List<GameRecord> records =
                historyManager.getHistory();

        sendMessage("HISTORY_START");

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                    "dd-MM-yyyy HH:mm:ss"
                );

        for (GameRecord record : records) {

            String message = "HISTORY_ITEM:"
                    + record.getPlayerX() + "|"
                    + record.getPlayerO() + "|"
                    + record.getResult() + "|"
                    + record.getPlayedAt().format(formatter);

            sendMessage(message);
        }

        sendMessage("HISTORY_END");

        System.out.println(
            "Match history sent successfully."
        );
    }

    // Save match result
    private void saveGameResult(String result) {

        System.out.println(
            "saveGameResult() called: " + result
        );

        if (!recordSaved) {

            GameRecord record = new GameRecord(
                "Player X",
                "Player O",
                result
            );

            historyManager.addRecord(record);

            recordSaved = true;

            System.out.println(
                "Record saved successfully."
            );

        } else {

            System.out.println(
                "Record already saved."
            );
        }
    }

    // Return history manager
    public GameHistoryManager getHistoryManager() {
        return historyManager;
    }
}
