
package com.mycompany.simpleserver;
import static java.lang.System.in;
import java.net.ServerSocket;
import java.net.Socket;

public class SimpleServer {

    public static void main(String[] args) throws Exception {
        String host = "localhost";
        int port = 5000;
        
        try (ServerSocket server =
                new ServerSocket(port)){
            
            System.out.println(
                    "Server Listining on port" + port
            );
        }
        try (ServerSocket server = new ServerSocket(5000)) {
            System.out.println("watting for clint " + port);
        }
        try (Socket socket = new Socket(host ,port)) {
            System.out.println(port + "Connected to Server " + host);
        }
    }
}

Socket socket = new Socket (
Socket . connect (
new InetSocketAddress ("localhost",5000),
3000
),
);
System.out.println(connect);
    
BufferedReader in new BufferedReader (
new InputStreamReader(socket.getInputStream())
);
String message = in.readLine();

System.out.println(
"Received : " + message);