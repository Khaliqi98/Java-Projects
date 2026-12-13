
package com.filetransfer;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.UUID;

public class FileServer {

    private static final int PORT = 5000;
    private static final int BUFFER_SIZE = 8192;
    private static final long MAX_FILE_SIZE = 50L * 1024 * 1024;

    private static final Path SAVE_DIRECTORY =
            Paths.get("received_files");

    public static void main(String[] args) {

        try {
            Files.createDirectories(SAVE_DIRECTORY);

            ServerSocket serverSocket =
                    new ServerSocket(PORT);

            System.out.println("Server started...");
            System.out.println("Waiting for clients on port " + PORT);

            while (true) {
                try (Socket socket = serverSocket.accept()) {

                    System.out.println(
                            "Client connected: " +
                            socket.getInetAddress()
                    );

                    receiveFile(socket);

                } catch (IOException e) {
                    System.out.println(
                            "Connection error: " + e.getMessage()
                    );
                }
            }

        } catch (IOException e) {
            System.out.println(
                    "Server error: " + e.getMessage()
            );
        }
    }

    private static void receiveFile(Socket socket)
            throws IOException {

        Path tempFile = null;

        try (
            DataInputStream input =
                new DataInputStream(
                    new BufferedInputStream(
                        socket.getInputStream()
                    )
                );

            DataOutputStream output =
                new DataOutputStream(
                    new BufferedOutputStream(
                        socket.getOutputStream()
                    )
                )
        ) {

            // Step 1: Receive filename
            String fileName = input.readUTF();

            // Step 2: Receive file size
            long fileSize = input.readLong();

            // Step 3: Validate filename and file size
            if (!isValidFileName(fileName)) {
                output.writeUTF("ERROR|Invalid filename");
                output.flush();
                return;
            }

            if (fileSize <= 0 || fileSize > MAX_FILE_SIZE) {
                output.writeUTF("ERROR|Invalid file size");
                output.flush();
                return;
            }

            System.out.println("Filename: " + fileName);
            System.out.println("File size: " + fileSize + " bytes");

            // Step 4: Create a temporary file
            tempFile = Files.createTempFile(
                    SAVE_DIRECTORY,
                    "upload_",
                    ".tmp"
            );

            byte[] buffer = new byte[BUFFER_SIZE];

            long totalReceived = 0;

            // Step 5: Receive file bytes
            try (
                BufferedOutputStream fileOutput =
                    new BufferedOutputStream(
                        Files.newOutputStream(tempFile)
                    )
            ) {

                while (totalReceived < fileSize) {

                    int bytesToRead = (int) Math.min(
                            buffer.length,
                            fileSize - totalReceived
                    );

                    int bytesRead = input.read(
                            buffer, 0, bytesToRead
                    );

                    if (bytesRead == -1) {
                        throw new EOFException(
                                "Connection closed before file completed"
                        );
                    }

                    fileOutput.write(buffer, 0, bytesRead);

                    totalReceived += bytesRead;

                    double progress =
                            (totalReceived * 100.0) / fileSize;

                    System.out.printf(
                            "\rReceived: %d / %d bytes (%.2f%%)",
                            totalReceived,
                            fileSize,
                            progress
                    );
                }
            }

            // Step 6: Store file with a unique safe name
            String uniqueName =
                    UUID.randomUUID() + "_" + fileName;

            Path destination =
                    SAVE_DIRECTORY.resolve(uniqueName);

            Files.move(tempFile, destination);
            tempFile = null;

            System.out.println("\nFile saved successfully!");
            System.out.println("Saved at: " + destination);

            // Step 7: Send confirmation to client
            output.writeUTF("OK|File received successfully");
            output.flush();

        } catch (EOFException e) {

            System.out.println("\nIncomplete file transfer: " +
                    e.getMessage());

            throw e;

        } catch (IOException e) {

            System.out.println("\nFile transfer error: " +
                    e.getMessage());

            throw e;

        } finally {

            // Delete incomplete temporary file
            if (tempFile != null) {
                Files.deleteIfExists(tempFile);
            }
        }
    }

    private static boolean isValidFileName(String fileName) {

        if (fileName == null ||
                fileName.isBlank() ||
                fileName.length() > 255 ||
                fileName.equals(".") ||
                fileName.equals("..")) {
            return false;
        }

        return fileName.indexOf('/') == -1 &&
               fileName.indexOf('\\') == -1 &&
               fileName.indexOf('\0') == -1;
    }
}
