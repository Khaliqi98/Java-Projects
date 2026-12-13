
package com.mycompany.serverdirectory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class ServerDirectory {

    // Store servers in ArrayList
    private static ArrayList<Server> servers = new ArrayList<>();

    // Retrieve servers by name using HashMap
    private static HashMap<String, Server> serverMap = new HashMap<>();

    // Add a server to both collections
    public static void addServer(Server server) {

        String key = server.getName().toLowerCase();

        if (serverMap.containsKey(key)) {
            System.out.println("Server name already exists!");
            return;
        }

        servers.add(server);
        serverMap.put(key, server);
    }

    // Display all servers
    public static void displayAllServers() {

        if (servers.isEmpty()) {
            System.out.println("No servers found.");
            return;
        }

        System.out.println("\n===== ALL SERVERS =====");

        for (Server server : servers) {
            server.displayInfo();
        }
    }

    // Search servers by protocol
    public static void searchByProtocol(String protocol) {

        boolean found = false;

        System.out.println("\n===== SEARCH RESULTS =====");

        for (Server server : servers) {

            if (server.getProtocol().equalsIgnoreCase(protocol)) {

                server.displayInfo();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No server found with this protocol.");
        }
    }

    // Search a server by name using HashMap
    public static void searchByName(String name) {

        Server server = serverMap.get(name.trim().toLowerCase());

        if (server != null) {
            System.out.println("\nServer found:");
            server.displayInfo();
        } else {
            System.out.println("Server not found!");
        }
    }

    // Main method
    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        // Add five sample servers
        addServer(new Server("Google", "google.com", 443, "HTTPS"));
        addServer(new Server("GitHub", "github.com", 443, "HTTPS"));
        addServer(new Server("DNS Server", "8.8.8.8", 53, "UDP"));
        addServer(new Server("FTP Server", "192.168.1.10", 21, "FTP"));
        addServer(new Server("Web Server", "192.168.1.20", 80, "HTTP"));

        int choice;

        do {

            System.out.println("\n==============================");
            System.out.println("       SERVER DIRECTORY");
            System.out.println("==============================");
            System.out.println("1. Display All Servers");
            System.out.println("2. Search Server by Protocol");
            System.out.println("3. Search Server by Name");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            try {
                choice = Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
                choice = 0;
                continue;
            }

            switch (choice) {

                case 1:
                    displayAllServers();
                    break;

                case 2:
                    System.out.print("Enter Protocol (TCP, UDP, HTTP, HTTPS, FTP, DNS): ");
                    String protocol = input.nextLine();

                    searchByProtocol(protocol);
                    break;

                case 3:
                    System.out.print("Enter Server Name: ");
                    String name = input.nextLine();

                    searchByName(name);
                    break;

                case 4:
                    System.out.println("Exiting Server Directory...");
                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }

        } while (choice != 4);

        input.close();
    }
}
