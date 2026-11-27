
package com.gridduel;

import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;
import javax.swing.SwingUtilities;

public class NetworkManager {

    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;

    private Thread receiveThread;

    private volatile boolean connected = false;
    private volatile boolean closing = false;

    private MessageListener listener;

    // Constructor
    public NetworkManager(MessageListener listener) {
        this.listener = listener;
    }

    // Connect to server
    public void connect(String address, int port)
            throws IOException {

        socket = new Socket(address, port);

        input = new BufferedReader(
            new InputStreamReader(
                socket.getInputStream()
            )
        );

        output = new PrintWriter(
            socket.getOutputStream(), true
        );

        connected = true;
        closing = false;

        System.out.println("Connected to server!");

        startReceiving();
    }

    // Send message
    public synchronized void sendMessage(String message) {

        if (connected && output != null) {

            output.println(message);

            if (output.checkError()) {
                System.out.println("Message sending failed.");
                closeConnection();
            } else {
                System.out.println("Sent: " + message);
            }
        }
    }

    // Receive messages in a separate thread
    private void startReceiving() {

        receiveThread = new Thread(() -> {

            try {

                while (connected) {

                    String message = input.readLine();

                    if (message == null) {
                        break;
                    }

                    System.out.println("Received: " + message);

                    // Notify GUI safely
                    if (listener != null) {

                        SwingUtilities.invokeLater(() -> {
                            listener.onMessageReceived(message);
                        });
                    }
                }

            } catch (IOException e) {

                if (!closing) {
                    System.out.println(
                        "Connection error: " + e.getMessage()
                    );
                }

            } finally {

                handleConnectionLost();
            }

        }, "GridDuel-Receive-Thread");

        receiveThread.start();
    }

    // Handle disconnection
    private void handleConnectionLost() {

        boolean notify = connected && !closing;

        connected = false;
        closing = true;

        closeSocket();

        if (notify && listener != null) {

            SwingUtilities.invokeLater(() -> {
                listener.onConnectionLost();
            });
        }
    }

    // Close connection
    public void closeConnection() {

        connected = false;
        closing = true;

        closeSocket();

        System.out.println("Connection closed.");
    }

    // Close socket and streams
    private void closeSocket() {

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.out.println("Error closing socket.");
        }
    }

    // Check connection status
    public boolean isConnected() {
        return connected;
    }
}
