
package com.mycompany.tcpchatapplication;

import java.io.*;
import java.net.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {

    private static final int PORT = 5000;

    private static final Set<ClientHandler> clients =
            ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {

        System.out.println("Chat Server Starting...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Server running on port " + PORT);
            System.out.println("Waiting for clients...");

            while (true) {

                Socket socket = serverSocket.accept();

                ClientHandler client =
                        new ClientHandler(socket);

                clients.add(client);

                Thread thread = new Thread(client);
                thread.start();
            }

        } catch (IOException e) {

            System.out.println("Server Error: " + e.getMessage());
        }
    }

    public static void broadcast(String message) {

        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    public static void removeClient(ClientHandler client) {
        clients.remove(client);
    }

    static class ClientHandler implements Runnable {

        private Socket socket;
        private BufferedReader input;
        private PrintWriter output;
        private String username;

        public ClientHandler(Socket socket) {
            this.socket = socket;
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

                output.println("Enter your username:");

                username = input.readLine();

                if (username == null || username.isBlank()) {
                    return;
                }

                System.out.println(username + " connected.");

                broadcast("SERVER: " + username + " joined the chat!");

                String message;

                while ((message = input.readLine()) != null) {

                    if (message.equalsIgnoreCase("exit")) {
                        break;
                    }

                    String formattedMessage =
                            username + ": " + message;

                    System.out.println(formattedMessage);

                    broadcast(formattedMessage);
                }

            } catch (IOException e) {

                System.out.println("Connection error: " + e.getMessage());

            } finally {

                removeClient(this);

                if (username != null) {
                    broadcast("SERVER: " + username + " left the chat!");
                    System.out.println(username + " disconnected.");
                }

                try {
                    socket.close();
                } catch (IOException e) {
                    System.out.println("Could not close connection.");
                }
            }
        }

        public void sendMessage(String message) {

            if (output != null) {
                output.println(message);
            }
        }
    }
}
