package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.URISyntaxException;

public class HttpServer {

    public static void main(String[] args) throws IOException, URISyntaxException {

        ServerSocket serverSocket = null;

        try {

            serverSocket = new ServerSocket(35000);

        } catch (IOException e) {

            System.err.println("Could not listen on port: 35000.");

            System.exit(1);

        }

        Socket clientSocket = null;

        boolean running = true;

        while (running) {

            try {

                System.out.println("Listo para recibir ...");

                clientSocket = serverSocket.accept();

            } catch (IOException e) {

                System.err.println("Accept failed.");

                System.exit(1);

            }

            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);

            BufferedReader in = new BufferedReader(

                    new InputStreamReader(

                            clientSocket.getInputStream()));

            String inputLine, outputLine;

            boolean isFirstLine = true;

            String reqpath = "";

            while ((inputLine = in.readLine()) != null) {

                System.out.println("Received: " + inputLine);

                if (isFirstLine) {

                    String[] flTokens = inputLine.split(" ");

                    String method = flTokens[0];

                    String struripath = flTokens[1];

                    String protocolversion = flTokens[2];

                    URI uripath = new URI(struripath);

                    reqpath = uripath.getPath();

                    System.out.println("Path: " + reqpath);

                    isFirstLine = false;

                }

                if (!in.ready()) {

                    break;

                }

            }

            if (reqpath.equals("/pi")) {

                outputLine

                        = "HTTP/1.1 200 OK\n\r"

                        + "Content-Type: text/html\n\r"

                        + "\n\r"

                        + "<!DOCTYPE html>"

                        + "<html>"

                        + "<head>"

                        + "<meta charset=\"UTF-8\">"

                        + "<title>Backend Service</title>\n"

                        + "</head>"

                        + "<body>"

                        + "PI= " + Math.PI

                        + "</body>"

                        + "</html>";

            } else {

                outputLine

                        = "HTTP/1.1 200 OK\n\r"

                        + "Content-Type: text/html\n\r"

                        + "\n\r"

                        + "<!DOCTYPE html>"

                        + "<html>"

                        + "<head>"

                        + "<meta charset=\"UTF-8\">"

                        + "<title>Title of the document</title>\n"

                        + "</head>"

                        + "<body>"

                        + "My Web Site"

                        + "</body>"

                        + "</html>";

            }

            out.println(outputLine);

            out.close();

            in.close();

            clientSocket.close();

        }

        serverSocket.close();

    }

}
