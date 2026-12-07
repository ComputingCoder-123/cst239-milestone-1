package edu.gcu.cst239.kabwe.elijah.milestone5.network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Objects;

import edu.gcu.cst239.kabwe.elijah.lab1.milestone_app.services.InventoryManager;
import edu.gcu.cst239.kabwe.elijah.lab1.milestone_app.services.InventoryService;

/**
 * Accepts Product Store clients and delegates each connection to its own worker thread.
 */
public class ProductStoreServer {
    private static final int DEFAULT_PORT = 5050;
    private static final String STUDENT_NAME = "Elijah Kabwe";

    private final int port;
    private final InventoryService inventoryService;

    /**
     * Creates a server with the shared inventory used by all client workers.
     *
     * @param port TCP port on which to accept clients
     * @param inventoryService shared inventory service for every client session
     */
    public ProductStoreServer(int port, InventoryService inventoryService) {
        this.port = port;
        this.inventoryService = Objects.requireNonNull(inventoryService, "inventoryService");
    }

    /**
     * Accepts client sockets and starts a worker thread for each connection.
     *
     * @throws IOException if the server socket cannot bind or accept connections
     */
    public void start() throws IOException {
        System.out.println("ProductStoreServer - " + STUDENT_NAME);
        System.out.println("Listening on port " + port);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                Thread workerThread = new Thread(
                        new ProductStoreServerWorker(clientSocket, inventoryService),
                        "product-store-client-" + clientSocket.getPort());
                workerThread.start();
            }
        }
    }

    /**
     * Starts the server with the default port or an optional first-argument port.
     *
     * @param args optional port argument
     * @throws IOException if the server cannot start
     */
    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        InventoryService inventoryService = new InventoryManager();
        new ProductStoreServer(port, inventoryService).start();
    }
}
