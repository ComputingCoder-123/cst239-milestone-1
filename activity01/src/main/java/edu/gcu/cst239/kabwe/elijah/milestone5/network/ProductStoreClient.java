package edu.gcu.cst239.kabwe.elijah.milestone5.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Command-line TCP client for interacting with the Product Store server.
 */
public class ProductStoreClient {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 5050;

    private final String host;
    private final int port;

    /**
     * Creates a client targeting the specified server.
     *
     * @param host server hostname or IP address
     * @param port server TCP port
     */
    public ProductStoreClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    /**
     * Forwards console commands to the server and prints each JSON response.
     *
     * @throws IOException if a socket or I/O error occurs
     */
    public void run() throws IOException {
        try (Socket socket = new Socket(host, port);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
             Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {

            System.out.println("Connected to ProductStoreServer at " + host + ":" + port);
            System.out.println("Enter commands (ALL, GET <id>, FIND <text>, DELETE <id>, SORT NAME, SORT PRICE) or '.' to quit:");

            while (scanner.hasNextLine()) {
                String input = scanner.nextLine();
                writer.println(input);
                if (".".equals(input.trim())) {
                    break;
                }
                String response = reader.readLine();
                if (response == null) {
                    System.out.println("Server closed connection.");
                    break;
                }
                System.out.println(response);
            }
        }
    }

    /**
     * Launches the client using optional host and port arguments.
     *
     * @param args optional host and port arguments
     * @throws IOException if the client cannot connect
     */
    public static void main(String[] args) throws IOException {
        String host = args.length > 0 ? args[0] : DEFAULT_HOST;
        int port = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_PORT;
        new ProductStoreClient(host, port).run();
    }
}
