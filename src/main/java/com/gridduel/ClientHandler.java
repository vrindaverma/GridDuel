package com.gridduel;

import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;

public class ClientHandler implements Runnable {

    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;
    private Thread clientThread;

    private GameServerManager serverManager;

    public ClientHandler(Socket socket,
                         GameServerManager serverManager)
            throws IOException {

        this.socket = socket;
        this.serverManager = serverManager;

        input = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

        output = new PrintWriter(socket.getOutputStream(), true);
    }

    public void start() {
        clientThread = new Thread(this, "GridDuel-ClientHandler");
        clientThread.start();
    }

    public synchronized void sendMessage(String message) {
        if (output != null && !socket.isClosed()) {
            output.println(message);
            System.out.println("Server sent: " + message);
        }
    }

    @Override
    public void run() {

        try {
            String message;

            while ((message = input.readLine()) != null) {

                System.out.println("Client message: " + message);

                serverManager.processClientMessage(message);
            }

        } catch (IOException e) {
            System.out.println("Client disconnected.");

        } finally {
            closeConnection();
            serverManager.clientDisconnected();
        }
    }

    public void closeConnection() {

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }

        } catch (IOException e) {
            System.out.println("Error closing client connection.");
        }
    }
}