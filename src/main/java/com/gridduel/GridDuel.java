package com.gridduel;

import javax.swing.*;

public class GridDuel {

    public static void main(String[] args) {

        // Create the game server
        GameServerManager server = new GameServerManager();

        // Start server on port 5000
        server.startServer(5000);

        // Open Host GUI
        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Grid Duel - Host");
java.net.URL iconURL =
        GridDuel.class.getResource("/gridduel-icon.png");

if (iconURL != null) {
    frame.setIconImage(new ImageIcon(iconURL).getImage());
}
            frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

frame.addWindowListener(new java.awt.event.WindowAdapter() {
    @Override
    public void windowClosing(java.awt.event.WindowEvent e) {
        server.stopServer();
        frame.dispose();
        System.exit(0);
    }
});
            frame.setSize(550, 650);
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);

            GameBoard game = new GameBoard(server);
            server.setHostBoard(game);
            frame.add(game);
            frame.setVisible(true);
        });
    }
}