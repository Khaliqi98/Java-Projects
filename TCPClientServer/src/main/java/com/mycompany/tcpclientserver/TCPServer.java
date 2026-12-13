
package com.mycompany.tcpclientserver;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPServer {

    public static void main(String[] args) {

        final int PORT = 5000;

        System.out.println("===== TCP SERVER =====");

        // Start the server
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Server started successfully.");
            System.out.println("Waiting for client connection...");
            System.out.println("Port: " + PORT);

            // Wait for a client
            try (Socket clientSocket = serverSocket.accept()) {

                System.out.println("\nClient connected!");
                System.out.println(
                        "Client IP: "
                        + clientSocket.getInetAddress().getHostAddress()
                );

                // Receive messages
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                clientSocket.getInputStream()
                        )
                );

                // Send messages
                PrintWriter writer = new PrintWriter(
                        clientSocket.getOutputStream(), true
                );

                String message;

                while ((message = reader.readLine()) != null) {

                    System.out.println("Client: " + message);

                    if (message.equalsIgnoreCase("exit")) {
                        System.out.println("Client requested disconnection.");
                        break;
                    }

                    String response =
                            "Hello Client! Message received.";

                    writer.println(response);

                    System.out.println("Server: " + response);
                }

                System.out.println("Client disconnected.");
            }

        } catch (IOException e) {

            System.out.println("Server Error: " + e.getMessage());
        }

        System.out.println("Server stopped.");
    }
}
