
package com.mycompany.sampleserver;
import java.net.ServerSocket;

public class SampleServer {

    public static void main(String[] args) throws Exception {
        int port = 5000;
        
        try (ServerSocket server =
                new ServerSocket(port)){
            
            System.out.println(
                    "Server Lestining on port" + port
            );
        }
    }
}
