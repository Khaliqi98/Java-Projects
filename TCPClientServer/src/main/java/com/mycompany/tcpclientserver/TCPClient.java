
package com.mycompany.tcpclientserver;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class TCPClient {

    public static void main(String[] args) {

        String hostname = "localhost";
        int port = 5000;

        System.out.println("===== TCP CLIENT =====");

        try (
            // Connect to server
            Socket socket = new Socket(hostname, port);

            // Read server responses
            BufferedReader serverReader = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );

            // Send messages to server
            PrintWriter serverWriter = new PrintWriter(
                socket.getOutputStream(), true
            );

            // Read keyboard input
            BufferedReader keyboard = new BufferedReader(
                new InputStreamReader(System.in)
            )
        ) {

            System.out.println("Connected to server!");
            System.out.println("Type your message (exit to quit).");

            String message;

            while (true) {

                System.out.print("\nYou: ");

                message = keyboard.readLine();

                if (message == null) {
                    break;
                }

                // Send message
                serverWriter.println(message);

                if (message.equalsIgnoreCase("exit")) {
                    System.out.println("Disconnecting...");
                    break;
                }

                // Receive server response
                String response = serverReader.readLine();

                if (response == null) {
                    System.out.println("Server closed the connection.");
                    break;
                }

                System.out.println("Server: " + response);
            }

        } catch (IOException e) {

            System.out.println(
                    "Client Error: " + e.getMessage()
            );
        }

        System.out.println("Client stopped.");
    }
}
