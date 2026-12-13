
package com.mycompany.serverdirectory;

public class Server {

    // Private fields (Encapsulation)
    private String name;
    private String host;
    private int port;
    private String protocol;

    // Constructor
    public Server(String name, String host, int port, String protocol) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Server name cannot be empty");
        }

        if (host == null || host.trim().isEmpty()) {
            throw new IllegalArgumentException("Host cannot be empty");
        }

        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Invalid port number");
        }

        if (protocol == null || protocol.trim().isEmpty()) {
            throw new IllegalArgumentException("Protocol cannot be empty");
        }

        String normalizedProtocol = protocol.trim().toUpperCase();

        if (!normalizedProtocol.matches("TCP|UDP|HTTP|HTTPS|FTP|DNS")) {
            throw new IllegalArgumentException("Unsupported protocol");
        }

        this.name = name.trim();
        this.host = host.trim();
        this.port = port;
        this.protocol = normalizedProtocol;
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getProtocol() {
        return protocol;
    }

    // Display server information
    public void displayInfo() {

        System.out.println("------------------------------");
        System.out.println("Server Name : " + name);
        System.out.println("Host        : " + host);
        System.out.println("Port        : " + port);
        System.out.println("Protocol    : " + protocol);
        System.out.println("------------------------------");
    }
}
