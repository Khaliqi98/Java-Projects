
package com.mycompany.io.demo;



import java.nio.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.*;
public class IODemo {
    public static void main (String [] args) {
        Path input = Path.of("input.txt");
        Path output = Path.of("summary.txt");
        int lines = 0, words = 0, characters = 0;
        try (BufferedReader reader = Files.newBufferedReader(input ,StandardCharsets.UTF_8)) {
            String line ;
            while((line =reader.readLine()) != null) {
                lines ++;
                characters += line.codePointCount(0,line.length());
                if (!line.isBlank()) words += line.trim().split("\\s+").length;

            }
            try (BufferedWriter writer = Files.newBufferedWriter(output,
                StandardCharsets.UTF_8
            )){
                writer.write("Lines : "+lines); writer.newLine();
                writer.write("Words : "+ words); writer.newLine();
                writer.write("Characters (excluding line breaks): " + characters); writer.newLine();
            }
            System.out.println("Lines =" + lines +"Words =" + words + "Character =" + characters);
            System.out.println("Saved report to : " + output.toAbsolutePath());

        
        }
        catch (IOException e) {
            System.out.println("Text I/O error : " + e.getMessage());
        }
    

    }
    
}

