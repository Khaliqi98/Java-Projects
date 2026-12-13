
package com.mycompany.networkinfo;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Scanner;

public class NetworkInfo {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        try {
            InetAddress localHost = InetAddress.getLocalHost();

            System.out.println("===== Local Network Information =====");

            System.out.println("Local Host Name: "
                    + localHost.getHostName());

            System.out.println("Local IP Address: "
                    + localHost.getHostAddress());

            System.out.println("\n===== Hostname Resolution =====");

            System.out.print("Enter a hostname: ");

            String hostname = input.nextLine().trim();

            if (hostname.isEmpty()) {
                System.out.println("Error: Hostname cannot be empty.");
                return;
            }

            try {
                InetAddress[] addresses =
                        InetAddress.getAllByName(hostname);

                System.out.println("\nIP Address(es) of " + hostname + ":");

                for (InetAddress address : addresses) {
                    System.out.println(address.getHostAddress());
                }

            } catch (UnknownHostException e) {
                System.out.println("Error: Unable to resolve hostname: "
                        + hostname);
            }

        } catch (UnknownHostException e) {
            System.out.println("Error: Could not retrieve local host information.");
        }

        input.close();
    }
}
