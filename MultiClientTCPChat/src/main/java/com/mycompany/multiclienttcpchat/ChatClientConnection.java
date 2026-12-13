
package com.mycompany.multiclienttcpchat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.function.Consumer;

public class ChatClientConnection {

    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;

    private volatile boolean connected = false;

    public void connect(
            String host,
            int port,
            String username,
            Consumer<String> messageListener,
            Runnable disconnectListener) throws IOException {

        socket = new Socket(host, port);

        input = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
        );

        output = new PrintWriter(
                socket.getOutputStream(), true
        );

        connected = true;

        // Request to join the chat
        sendCommand("JOIN " + username);

        Thread readerThread = new Thread(() -> {

            try {
                String message;

                while (connected && (message = input.readLine()) != null) {
                    messageListener.accept(message);
                }

            } catch (IOException e) {

                if (connected) {
                    messageListener.accept(
                            "INFO CONNECTION_ERROR " + e.getMessage()
                    );
                }

            } finally {

                closeSocket();
                disconnectListener.run();
            }

        }, "Chat-Reader");

        readerThread.setDaemon(true);
        readerThread.start();
    }

    public synchronized void sendCommand(String command) {

        if (connected && output != null) {
            output.println(command);
        }
    }

    public void disconnect() {

        if (connected) {
            sendCommand("QUIT");
            closeSocket();
        }
    }

    private synchronized void closeSocket() {

        if (!connected) {
            return;
        }

        connected = false;

        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            System.out.println("Error closing connection.");
        }
    }

    public boolean isConnected() {
        return connected;
    }
}
