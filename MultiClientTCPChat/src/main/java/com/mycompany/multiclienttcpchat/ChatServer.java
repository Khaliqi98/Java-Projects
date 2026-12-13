
package com.mycompany.multiclienttcpchat;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

public class ChatServer {

    private static final int PORT = 5000;
    private static final int THREAD_POOL_SIZE = 10;

    // Stores only clients that have successfully joined
    private final ConcurrentHashMap<String, ClientHandler> clients =
            new ConcurrentHashMap<>();

    // Tracks all accepted connections, including clients not yet logged in
    private final Set<ClientHandler> allHandlers =
            ConcurrentHashMap.newKeySet();

    private final ExecutorService threadPool =
            Executors.newFixedThreadPool(THREAD_POOL_SIZE);

    private ServerSocket serverSocket;
    private volatile boolean running = true;

    public void start() {

        try {
            serverSocket = new ServerSocket(PORT);

            System.out.println("================================");
            System.out.println("       CHAT SERVER STARTED");
            System.out.println("================================");
            System.out.println("Port: " + PORT);
            System.out.println("Thread Pool Size: " + THREAD_POOL_SIZE);
            System.out.println("Waiting for clients...");

            while (running) {

                Socket socket = serverSocket.accept();

                System.out.println(
                        "New connection: " + socket.getRemoteSocketAddress()
                );

                ClientHandler handler = new ClientHandler(socket, this);
                allHandlers.add(handler);

                try {
                    threadPool.execute(handler);
                } catch (RejectedExecutionException e) {
                    allHandlers.remove(handler);
                    handler.closeConnection();
                }
            }

        } catch (IOException e) {

            if (running) {
                System.out.println("Server error: " + e.getMessage());
            }

        } finally {
            shutdown();
        }
    }

    public boolean registerClient(String username, ClientHandler handler) {

        return clients.putIfAbsent(username, handler) == null;
    }

    public void removeClient(String username, ClientHandler handler) {

        if (username != null) {
            clients.remove(username, handler);
        }
    }

    public void removeHandler(ClientHandler handler) {
        allHandlers.remove(handler);
    }

    public void broadcast(String message) {

        for (ClientHandler client : clients.values()) {
            client.sendMessage(message);
        }
    }

    public void sendUserList(ClientHandler requester) {

        String usernames = String.join(",", clients.keySet());

        requester.sendMessage("USERS " + usernames);
    }

    public void shutdown() {

        if (!running) {
            return;
        }

        running = false;

        System.out.println("\nShutting down chat server...");

        for (ClientHandler handler : allHandlers) {
            handler.sendMessage("INFO SERVER_SHUTDOWN");
            handler.closeConnection();
        }

        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.out.println("Error closing server socket.");
        }

        threadPool.shutdownNow();

        System.out.println("Server stopped.");
    }

    public static void main(String[] args) {
        ChatServer server = new ChatServer();
        server.start();
    }
}
