
package com.mycompany.networkconnectiontester;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.NoRouteToHostException;
import java.io.IOException;
import java.util.Scanner;

public class NetworkConnectionTester {

    // Validate hostname or IP address
    public static boolean isValidHost(String host) {

        if (host == null || host.isEmpty() || host.length() > 253) {
            return false;
        }

        if (host.contains(" ") || host.contains("/") || host.contains("\\")) {
            return false;
        }

        // Allow IPv6 literals
        if (host.matches("[0-9a-fA-F:]+")) {
            return true;
        }

        // Validate domain name or IPv4-like hostname syntax
        if (!host.matches("[a-zA-Z0-9.-]+")) {
            return false;
        }

        if (host.startsWith(".") || host.endsWith(".")
                || host.contains("..")) {
            return false;
        }

        String[] labels = host.split("\\.");

        for (String label : labels) {
            if (label.isEmpty()
                    || label.startsWith("-")
                    || label.endsWith("-")) {
                return false;
            }
        }

        return true;
    }

    // Validate port number
    public static boolean isValidPort(int port) {
        return port >= 1 && port <= 65535;
    }

    // Validate timeout
    public static boolean isValidTimeout(int timeout) {
        return timeout >= 1 && timeout <= 60000;
    }

    // Test TCP connection
    public static void testConnection(
            String hostname,
            int port,
            int timeout
    ) {

        System.out.println("\n================================");
        System.out.println("       NETWORK CONNECTION TEST");
        System.out.println("================================");

        System.out.println("Hostname : " + hostname);
        System.out.println("Port     : " + port);
        System.out.println("Timeout  : " + timeout + " ms");

        try {

            // Resolve hostname
            System.out.println("\n[1] Resolving hostname...");

            InetAddress[] addresses =
                    InetAddress.getAllByName(hostname);

            System.out.println("DNS resolution successful!");

            boolean connected = false;

            // Display all resolved IP addresses
            for (InetAddress address : addresses) {

                String ip = address.getHostAddress();

                System.out.println("Resolved IP: " + ip);

                if (connected) {
                    continue;
                }

                System.out.println("\n[2] Testing TCP connection to " + ip);

                // Try-with-resources automatically closes Socket
                try (Socket socket = new Socket()) {

                    socket.connect(
                            new InetSocketAddress(address, port),
                            timeout
                    );

                    connected = true;

                    System.out.println("\nSUCCESS!");
                    System.out.println("TCP connection established.");
                    System.out.println("Remote Address: "
                            + socket.getRemoteSocketAddress());

                } catch (SocketTimeoutException e) {

                    System.out.println("FAILED: Connection timed out.");

                    printDiagnostics(e);

                } catch (ConnectException e) {

                    System.out.println("FAILED: Connection refused.");

                    printDiagnostics(e);

                } catch (NoRouteToHostException e) {

                    System.out.println("FAILED: No route to host.");

                    printDiagnostics(e);

                } catch (SecurityException e) {

                    System.out.println("FAILED: Connection blocked by security policy.");

                    printDiagnostics(e);

                } catch (IOException e) {

                    System.out.println("FAILED: Network I/O error.");

                    printDiagnostics(e);
                }
            }

            if (!connected) {
                System.out.println("\nRESULT: Connection failed.");
            }

        } catch (UnknownHostException e) {

            System.out.println("\nFAILED: Unknown hostname.");
            System.out.println("Please check the hostname or DNS settings.");

            printDiagnostics(e);
        }
    }

    // Developer diagnostic information
    public static void printDiagnostics(Exception e) {

        System.err.println("\n[DEVELOPER DIAGNOSTICS]");
        System.err.println("Exception: " + e.getClass().getName());
        System.err.println("Message: " + e.getMessage());

        System.err.println("Stack Trace:");

        e.printStackTrace(System.err);

        System.err.println("[END DIAGNOSTICS]\n");
    }

    // Main method
    public static void main(String[] args) {

        try (Scanner input = new Scanner(System.in)) {

            System.out.println("====================================");
            System.out.println("     JAVA NETWORK CONNECTION TESTER");
            System.out.println("====================================");

            // Get hostname
            System.out.print("Enter Hostname: ");

            String hostname = input.nextLine().trim();

            if (!isValidHost(hostname)) {
                System.out.println("Error: Invalid hostname or IP address.");
                return;
            }

            // Get port
            System.out.print("Enter Port: ");

            String portText = input.nextLine().trim();

            int port;

            try {
                port = Integer.parseInt(portText);

            } catch (NumberFormatException e) {

                System.out.println("Error: Port must be an integer.");
                System.err.println("[DEVELOPER DIAGNOSTICS]");
                e.printStackTrace(System.err);
                return;
            }

            if (!isValidPort(port)) {
                System.out.println(
                        "Error: Port must be between 1 and 65535."
                );
                return;
            }

            // Get timeout
            System.out.print("Enter Timeout (ms, 1-60000): ");

            String timeoutText = input.nextLine().trim();

            int timeout;

            try {
                timeout = Integer.parseInt(timeoutText);

            } catch (NumberFormatException e) {

                System.out.println("Error: Timeout must be an integer.");
                System.err.println("[DEVELOPER DIAGNOSTICS]");
                e.printStackTrace(System.err);
                return;
            }

            if (!isValidTimeout(timeout)) {
                System.out.println(
                        "Error: Timeout must be between 1 and 60000 ms."
                );
                return;
            }

            // Start network test
            testConnection(hostname, port, timeout);
        }
    }
}
