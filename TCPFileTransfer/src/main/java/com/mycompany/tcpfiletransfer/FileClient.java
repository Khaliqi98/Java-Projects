
package com.filetransfer;

import java.io.*;
import java.net.*;
import java.nio.file.*;

public class FileClient {

    private static final String SERVER_HOST = "127.0.0.1";
    private static final int SERVER_PORT = 5000;
    private static final int BUFFER_SIZE = 8192;
    private static final long MAX_FILE_SIZE = 50L * 1024 * 1024;

    public static void main(String[] args) {

        if (args.length != 1) {
            System.out.println(
                    "Usage: java FileClient <file-path>"
            );
            return;
        }

        Path filePath = Paths.get(args[0]);

        // Validate file
        if (!Files.isRegularFile(filePath) ||
                !Files.isReadable(filePath)) {

            System.out.println("Invalid or unreadable file.");
            return;
        }

        try {
            long fileSize = Files.size(filePath);

            if (fileSize <= 0 || fileSize > MAX_FILE_SIZE) {
                System.out.println("Invalid file size.");
                return;
            }

            String fileName =
                    filePath.getFileName().toString();

            sendFile(filePath, fileName, fileSize);

        } catch (IOException e) {

            System.out.println(
                    "File error: " + e.getMessage()
            );
        }
    }

    private static void sendFile(
            Path filePath,
            String fileName,
            long fileSize
    ) {

        try (
            Socket socket = new Socket();

        ) {

            // Connect to server with timeout
            socket.connect(
                    new InetSocketAddress(
                            SERVER_HOST,
                            SERVER_PORT
                    ),
                    5000
            );

            System.out.println("Connected to server!");

            try (
                DataOutputStream output =
                    new DataOutputStream(
                        new BufferedOutputStream(
                            socket.getOutputStream()
                        )
                    );

                DataInputStream input =
                    new DataInputStream(
                        new BufferedInputStream(
                            socket.getInputStream()
                        )
                    );

                BufferedInputStream fileInput =
                    new BufferedInputStream(
                        Files.newInputStream(filePath)
                    )
            ) {

                // Step 1: Send filename
                output.writeUTF(fileName);

                // Step 2: Send file size
                output.writeLong(fileSize);

                byte[] buffer = new byte[BUFFER_SIZE];

                long totalSent = 0;

                // Step 3: Send file bytes
                while (totalSent < fileSize) {

                    int bytesToRead = (int) Math.min(
                            buffer.length,
                            fileSize - totalSent
                    );

                    int bytesRead = fileInput.read(
                            buffer, 0, bytesToRead
                    );

                    if (bytesRead == -1) {
                        throw new EOFException(
                                "Source file ended unexpectedly"
                        );
                    }

                    output.write(buffer, 0, bytesRead);

                    totalSent += bytesRead;

                    double progress =
                            (totalSent * 100.0) / fileSize;

                    System.out.printf(
                            "\rSent: %d / %d bytes (%.2f%%)",
                            totalSent,
                            fileSize,
                            progress
                    );
                }

                // Ensure all data is sent
                output.flush();

                System.out.println("\nWaiting for server response...");

                // Step 4: Receive server response
                String response = input.readUTF();

                System.out.println("Server response: " + response);

                if (response.startsWith("OK|")) {
                    System.out.println("Transfer completed!");
                } else {
                    System.out.println("Transfer rejected!");
                }
            }

        } catch (ConnectException e) {

            System.out.println("Cannot connect to server.");

        } catch (SocketTimeoutException e) {

            System.out.println("Connection timed out.");

        } catch (EOFException e) {

            System.out.println(
                    "Unexpected end of connection: " +
                    e.getMessage()
            );

        } catch (IOException e) {

            System.out.println(
                    "Network or file error: " +
                    e.getMessage()
            );
        }
    }
}
