package com.gridduel;

public class ServerTest {

    public static void main(String[] args) {

        GameServerManager server = new GameServerManager();

        server.startServer(5000);
    }
}