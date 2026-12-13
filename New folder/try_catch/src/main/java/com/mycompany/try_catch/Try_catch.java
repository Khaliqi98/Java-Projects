
package com.mycompany.try_catch;


public class Try_catch {

    public static void main(String[] args) {
        try {
            int Port = Integer.parseInt("5000") ;
            System.out.println("Port :" + Port);
        }
        catch (NumberFormatException ex) {
            System.out.println("Invalid port Number");
        }
    }
}
