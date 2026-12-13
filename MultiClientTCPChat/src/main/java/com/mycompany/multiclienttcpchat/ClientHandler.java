
package com.mycompany.multiclienttcpchat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final ChatServer server;

    private BufferedReader input;
    private PrintWriter output;

    private volatile String username;
    private volatile boolean connected = true;

    public ClientHandler(Socket socket, ChatServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {

        try {
            input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            output = new PrintWriter(
                    socket.getOutputStream(), true
            );

            String message;

            while (connected && (message = input.readLine()) != null) {

                System.out.println(
                        "Received from " + socket.getRemoteSocketAddress()
                        + ": " + message
                );

                handleCommand(message);
            }

        } catch (IOException e) {

            if (connected) {
                System.out.println(
                        "Connection error: " + e.getMessage()
                );
            }

        } finally {
            disconnect();
        }
    }

    private void handleCommand(String message) {

        if (message.startsWith("JOIN ")) {

            handleJoin(message.substring(5).trim());

        } else if (message.equals("USERS")) {

            if (username == null) {
                sendMessage("ERROR NOT_JOINED");
            } else {
                server.sendUserList(this);
            }

        } else if (message.startsWith("MSG ")) {

            handleChatMessage(message.substring(4));

        } else if (message.equals("QUIT")) {

            connected = false;

        } else {

            sendMessage("ERROR UNKNOWN_COMMAND");
        }
    }

    private void handleJoin(String requestedUsername) {

        if (username != null) {
            sendMessage("ERROR ALREADY_JOINED");
            return;
        }

        if (!requestedUsername.matches("[A-Za-z0-9_]{3,20}")) {
            sendMessage("ERROR INVALID_USERNAME");
            return;
        }

        if (server.registerClient(requestedUsername, this)) {

            username = requestedUsername;

            sendMessage("OK JOINED " + username);

            server.broadcast("INFO " + username + " JOINED");

            System.out.println(username + " joined the chat.");

        } else {

            sendMessage("ERROR USERNAME_TAKEN");
        }
    }

    private void handleChatMessage(String text) {

        if (username == null) {
            sendMessage("ERROR NOT_JOINED");
            return;
        }

        if (text.isBlank()) {
            sendMessage("ERROR EMPTY_MESSAGE");
            return;
        }

        server.broadcast("MSG " + username + " " + text);
    }

    public synchronized void sendMessage(String message) {

        if (output != null && connected) {
            output.println(message);

            if (output.checkError()) {
                disconnect();
            }
        }
    }

    private void disconnect() {

        if (!connected) {
            return;
        }

        connected = false;

        String oldUsername = username;

        server.removeClient(oldUsername, this);
        server.removeHandler(this);

        try {
            socket.close();
        } catch (IOException e) {
            System.out.println("Error closing client socket.");
        }

        if (oldUsername != null) {

            server.broadcast("INFO " + oldUsername + " LEFT");

            System.out.println(oldUsername + " left the chat.");
        }
    }

    public void closeConnection() {
        disconnect();
    }
}
