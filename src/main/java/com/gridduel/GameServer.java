
package com.gridduel;

import java.net.ServerSocket;
import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;

public class GameServer {

    public static void main(String[] args) {

        int port = 5000;

        System.out.println("GridDuel Server Starting...");

        try (ServerSocket serverSocket =
                 new ServerSocket(port)) {

            System.out.println("Server is ready.");
            System.out.println("Waiting for client...");

            try (Socket socket = serverSocket.accept();

                 BufferedReader input = new BufferedReader(
                     new InputStreamReader(
                         socket.getInputStream()
                     )
                 );

                 PrintWriter output = new PrintWriter(
                     socket.getOutputStream(), true
                 )) {

                System.out.println("Client connected!");

                // Continuous communication
                for (int i = 1; i <= 5; i++) {

                    // Send message
                    output.println("MESSAGE " + i);

                    System.out.println(
                        "Server sent: MESSAGE " + i
                    );

                    // Receive response
                    String response = input.readLine();

                    if (response == null) {
                        System.out.println("Client disconnected.");
                        break;
                    }

                    System.out.println(
                        "Client replied: " + response
                    );
                }

                System.out.println("Communication completed.");
            }

        } catch (IOException e) {

            System.out.println(
                "Server error: " + e.getMessage()
            );
        }
    }
}
