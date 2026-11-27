
package com.gridduel;

import java.net.ServerSocket;
import java.net.Socket;
import java.io.IOException;
import javax.swing.SwingUtilities;

public class GameServerManager {
    private GameHistoryManager historyManager = new GameHistoryManager();

    private boolean recordSaved = false;
    private ServerSocket serverSocket;
    private ClientHandler clientHandler;

    private Game game = new Game();

    private volatile boolean running = false;

    private GameBoard hostBoard;
    private boolean hostRematchRequested = false;
    private boolean clientRematchRequested = false;
    // Register the Host GUI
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

                System.out.println("Player O connected!");

                clientHandler = new ClientHandler(socket, this);
                clientHandler.start();

            } catch (IOException e) {

                System.out.println("Server error: " + e.getMessage());

            }

        }, "GridDuel-Server-Thread");

        serverThread.start();
    }

    // Convert board into a nine-character message
    private String getBoardText() {

        char[] board = game.getBoard();
        StringBuilder text = new StringBuilder();

        for (char cell : board) {
            text.append(cell == '\0' ? '-' : cell);
        }

        return text.toString();
    }

    // Update Host GUI
    private void updateHostBoard() {

        String boardText = getBoardText();

        if (hostBoard != null) {
            SwingUtilities.invokeLater(() -> {
                hostBoard.updateBoard(boardText);
            });
        }
    }

    // Update turn in Host GUI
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

    // Process Player O's move
    public synchronized void processClientMessage(String message) {

        System.out.println("Processing client message: " + message);

        try {
            if (message.equals("REMATCH")) {

    if (!game.isGameOver()) {
        sendMessage("ERROR:GAME_NOT_OVER");
        return;
    }

    clientRematchRequested = true;

    System.out.println("Player O requested rematch.");

    checkRematchRequests();

    return;
}
            if (message.startsWith("MOVE:")) {

                int position = Integer.parseInt(message.substring(5));

                if (game.getCurrentPlayer() != 'O') {
                    sendMessage("ERROR:NOT_YOUR_TURN");
                    return;
                }

                boolean valid = game.makeMove(position);

                if (!valid) {
                    sendMessage("ERROR:INVALID_MOVE");
                    return;
                }

                System.out.println("Player O move accepted: " + position);

                String boardText = getBoardText();

                // Send board to Player O
                sendMessage("BOARD:" + boardText);

                // Update Host GUI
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

                    sendMessage("TURN:" + game.getCurrentPlayer());
                    updateHostTurn(game.getCurrentPlayer());
                }
            }

        } catch (NumberFormatException e) {

            sendMessage("ERROR:INVALID_POSITION");
        }
    }

    // Process Player X's move
    public synchronized void processHostMove(int position) {

        if (!running) {
            return;
        }

        if (game.getCurrentPlayer() != 'X') {
            return;
        }

        boolean valid = game.makeMove(position);

        if (!valid) {
            return;
        }

        System.out.println("Player X move accepted: " + position);

        String boardText = getBoardText();

        // Update Host GUI
        updateHostBoard();

        // Send board to Player O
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

            sendMessage("TURN:" + game.getCurrentPlayer());
            updateHostTurn(game.getCurrentPlayer());
        }
    }

    // Send message to client
    public void sendMessage(String message) {

        if (clientHandler != null) {
            clientHandler.sendMessage(message);
        }
    }

    // Check server status
    public boolean isRunning() {
        return running;
    }

    // Stop server
    public void stopServer() {

        running = false;

        try {

            if (clientHandler != null) {
                clientHandler.closeConnection();
            }

            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }

            System.out.println("Server stopped.");

        } catch (IOException e) {

            System.out.println("Error stopping server.");
        }
    }
    // Player X requests a rematch
public synchronized boolean requestHostRematch() {

    if (!game.isGameOver()) {
        return false;
    }

    hostRematchRequested = true;
    sendMessage("REMATCH_REQUEST:X");
    System.out.println("Player X requested rematch.");

    checkRematchRequests();

    return true;
}

// Check whether both players have agreed
private synchronized void checkRematchRequests() {

    if (hostRematchRequested && clientRematchRequested) {

        game.resetGame();
        recordSaved = false;
        hostRematchRequested = false;
        clientRematchRequested = false;

        System.out.println("Rematch accepted. New game started!");

        // Reset Host GUI
        if (hostBoard != null) {
            SwingUtilities.invokeLater(() -> {
                hostBoard.resetBoardFromServer();
            });
        }

        // Reset Client GUI
        sendMessage("RESET");
    }
}
public synchronized void clientDisconnected() {

    // Ignore disconnection if the server is already shutting down
    if (!running) {
        return;
    }

    System.out.println("Player O disconnected!");

    // Stop accepting moves
    running = false;

    // Close the server socket
    try {
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    } catch (IOException e) {
        System.out.println("Error closing server socket.");
    }

    // Notify the Host GUI
    if (hostBoard != null) {
        SwingUtilities.invokeLater(() -> {
            hostBoard.showOpponentDisconnected();
        });
    }
}
private void saveGameResult(String result) {

    System.out.println("saveGameResult() called: " + result);

    if (!recordSaved) {

        GameRecord record = new GameRecord(
                "Player X",
                "Player O",
                result
        );

        historyManager.addRecord(record);

        recordSaved = true;

        System.out.println("Record saved successfully.");
    } else {
        System.out.println("Record already saved.");
    }
}
public GameHistoryManager getHistoryManager() {
    return historyManager;
}
}
