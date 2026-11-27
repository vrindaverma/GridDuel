
package com.gridduel;

public class GameClient {

    public static void main(String[] args) {

        NetworkManager network = new NetworkManager(
            new MessageListener() {

                @Override
                public void onMessageReceived(String message) {
                    System.out.println("Server message: " + message);
                }

                @Override
                public void onConnectionLost() {
                    System.out.println("Server disconnected.");
                }
            }
        );

        try {
            network.connect("localhost", 5000);

            // Test move: Player O attempts position 4.
            try {
    Thread.sleep(4000);
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}

network.sendMessage("MOVE:0");

        } catch (Exception e) {
            System.out.println(
                "Connection error: " + e.getMessage()
            );
        }
    }
}
