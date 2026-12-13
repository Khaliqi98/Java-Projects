
package com.mycompany.tcpchatapplication;

import java.io.*;
import java.net.*;

public class ChatClient {

    public static void main(String[] args) {

        try (
            Socket socket = new Socket("localhost", 5000);

            BufferedReader keyboard = new BufferedReader(
                    new InputStreamReader(System.in)
            );

            BufferedReader input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            PrintWriter output = new PrintWriter(
                    socket.getOutputStream(), true
            )
        ) {

            System.out.println("Connected to Chat Server!");

            // Receive username prompt
            System.out.println(input.readLine());

            String username = keyboard.readLine();
            output.println(username);

            // Separate thread for receiving messages
            Thread receiver = new Thread(() -> {

                try {
                    String message;

                    while ((message = input.readLine()) != null) {
                        System.out.println("\n" + message);
                        System.out.print("Message: ");
                    }

                } catch (IOException e) {
                    System.out.println("Disconnected from server.");
                }
            });

            receiver.setDaemon(true);
            receiver.start();

            // Main thread sends messages
            String message;

            while ((message = keyboard.readLine()) != null) {

                output.println(message);

                if (message.equalsIgnoreCase("exit")) {
                    break;
                }

                System.out.print("Message: ");
            }

            System.out.println("You left the chat.");

        } catch (IOException e) {

            System.out.println("Client Error: " + e.getMessage());
        }
    }
}
