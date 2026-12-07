package edu.gcu.cst239.kabwe.elijah.milestone5.service;

import java.util.Locale;
import java.util.Objects;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;

import edu.gcu.cst239.kabwe.elijah.lab1.milestone_app.services.InventoryService;

/**
 * Parses Product Store commands and delegates inventory operations to an injected service.
 */
public class ProductCommandService {
    private final InventoryService inventoryService;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .findAndRegisterModules()
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    /**
     * Creates a command service backed by the supplied inventory service.
     *
     * @param inventoryService inventory operations used to fulfill commands
     */
    public ProductCommandService(InventoryService inventoryService) {
        this.inventoryService = Objects.requireNonNull(inventoryService, "inventoryService");
    }

    /**
     * Processes a command string and returns its JSON response.
     *
     * @param message raw command string received from a client
     * @return JSON-formatted response string
     */
    public String processMessage(String message) {
        if (message == null || message.isBlank()) {
            return error("Command is required");
        }

        String[] parts = message.trim().split("\\s+", 2);
        String command = parts[0].toUpperCase(Locale.ROOT);
        try {
            return switch (command) {
                case "ALL" -> json(inventoryService.getAllInventoryItems());
                case "GET" -> get(parts);
                case "FIND" -> json(inventoryService.searchProductsByName(
                        parts.length > 1 ? parts[1] : ""));
                case "DELETE" -> delete(parts);
                case "SORT" -> sort(parts);
                default -> error("Unknown command: " + command);
            };
        } catch (RuntimeException exception) {
            String errorMessage = exception.getMessage();
            return error(errorMessage == null ? exception.getClass().getSimpleName() : errorMessage);
        }
    }

    private String get(String[] parts) {
        requireLength(parts, 2, "Usage: GET id");
        var item = inventoryService.getInventoryItemByProductId(Integer.parseInt(parts[1]));
        return item == null ? "[]" : json(item);
    }

    private String delete(String[] parts) {
        requireLength(parts, 2, "Usage: DELETE id");
        inventoryService.removeProductById(Integer.parseInt(parts[1]));
        return json(inventoryService.getAllInventoryItems());
    }

    private String sort(String[] parts) {
        requireLength(parts, 2, "Usage: SORT NAME or SORT PRICE");
        return switch (parts[1].toUpperCase(Locale.ROOT)) {
            case "NAME" -> json(inventoryService.getInventoryItemsSortedByNameAscending());
            case "PRICE" -> json(inventoryService.getInventoryItemsSortedByPriceAscending());
            default -> error("Invalid sort criteria. Use NAME or PRICE");
        };
    }

    private void requireLength(String[] parts, int expected, String usage) {
        if (parts.length < expected) {
            throw new IllegalArgumentException(usage);
        }
    }

    private String json(Object data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException exception) {
            return error("JSON serialization error: " + exception.getOriginalMessage());
        }
    }

    private String error(String message) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("error", message);
        return node.toString();
    }
}
