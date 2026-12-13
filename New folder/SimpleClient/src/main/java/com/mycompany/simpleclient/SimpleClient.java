
package com.mycompany.simpleclient;
import java.net.Socket ;

public class SimpleClient {

    public static void main(String[] args) throws Exception {
        String host = "localhost" ;
        int port = 5000;
        
        try (Socket socket = new Socket(host,port)) {
            System.out.println("Connected to Server");
        }
      
    }
}
