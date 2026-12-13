
package com.mycompany.networkinformation;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Scanner;

public class NetworkInformation {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.println("================================");
        System.out.println("     NETWORK INFORMATION TOOL");
        System.out.println("================================");

        System.out.print("Enter Hostname (e.g. google.com): ");

        String hostname = input.nextLine().trim();

        if (hostname.isEmpty()) {
            System.out.println("Error: Hostname cannot be empty.");
            input.close();
            return;
        }

        try {

            // Retrieve all IP addresses
            InetAddress[] addresses =
                    InetAddress.getAllByName(hostname);

            System.out.println("\nHostname: " + hostname);

            System.out.println("Total IP Addresses: "
                    + addresses.length);

            System.out.println("\nIP Addresses:");

            for (InetAddress address : addresses) {

                System.out.println(
                        address.getHostAddress()
                );
            }

        } catch (UnknownHostException e) {

            System.out.println(
                    "Error: Unknown Host - " + hostname
            );

            System.out.println(
                    "Please check the hostname or DNS connection."
            );

        } finally {
            input.close();
        }
    }
}
