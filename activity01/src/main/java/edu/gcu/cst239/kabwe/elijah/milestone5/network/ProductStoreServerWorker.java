package edu.gcu.cst239.kabwe.elijah.milestone5.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import edu.gcu.cst239.kabwe.elijah.lab1.milestone_app.services.InventoryService;
import edu.gcu.cst239.kabwe.elijah.milestone5.service.ProductCommandService;

/**
 * Handles one connected Product Store client session on its own thread.
 */
public class ProductStoreServerWorker implements Runnable {
    private final Socket clientSocket;
    private final ProductCommandService commandService;

    /**
     * Creates a worker for one client and injects the shared inventory into its command service.
     *
     * @param clientSocket connected socket owned by this worker
     * @param inventoryService shared inventory service used across client sessions
     */
    public ProductStoreServerWorker(Socket clientSocket, InventoryService inventoryService) {
        this.clientSocket = Objects.requireNonNull(clientSocket, "clientSocket");
        this.commandService = new ProductCommandService(
                Objects.requireNonNull(inventoryService, "inventoryService"));
    }

    /**
     * Processes commands until the client disconnects or sends the period quit command.
     */
    @Override
    public void run() {
        String endpoint = String.valueOf(clientSocket.getRemoteSocketAddress());
        System.out.println("[Server] Client connected: " + endpoint);

        try (Socket socket = clientSocket;
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)) {
            String request;
            while ((request = reader.readLine()) != null) {
                System.out.println("[Server] Request from " + endpoint + ": " + request);
                if (".".equals(request.trim())) {
                    break;
                }
                writer.println(commandService.processMessage(request));
            }
        } catch (IOException exception) {
            System.err.println("[Server] Client connection error (" + endpoint + "): "
                    + exception.getMessage());
        } finally {
            System.out.println("[Server] Client disconnected: " + endpoint);
        }
    }
}
