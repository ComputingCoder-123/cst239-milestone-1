package edu.gcu.cst239.kabwe.elijah.milestone5.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import edu.gcu.cst239.kabwe.elijah.lab1.milestone_app.services.InventoryManager;
import edu.gcu.cst239.kabwe.elijah.lab1.milestone_app.services.InventoryService;

class ProductCommandServiceTest {
    private final InventoryService inventoryService = new InventoryManager();
    private final ProductCommandService commandService = new ProductCommandService(inventoryService);
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void allSerializesInventoryIncludingProductManufactureDates() throws Exception {
        JsonNode response = objectMapper.readTree(commandService.processMessage("ALL"));

        assertTrue(response.isArray());
        assertEquals(3, response.size());
        assertTrue(response.get(0).get("product").has("dateOfManufacture"));
        assertTrue(response.get(0).get("product").get("dateOfManufacture").isTextual());
    }

    @Test
    void deleteChangesTheInventoryReturnedBySubsequentCommands() throws Exception {
        JsonNode afterDelete = objectMapper.readTree(commandService.processMessage("DELETE 2"));
        JsonNode afterFollowUp = objectMapper.readTree(commandService.processMessage("ALL"));
        List<Integer> ids = afterFollowUp.findValues("id").stream()
                .map(JsonNode::asInt)
                .toList();

        assertEquals(2, afterDelete.size());
        assertFalse(ids.contains(2));
    }

    @Test
    void findAndSortUseTheInjectedInventoryService() throws Exception {
        JsonNode found = objectMapper.readTree(commandService.processMessage("FIND mouse"));
        JsonNode sorted = objectMapper.readTree(commandService.processMessage("SORT PRICE"));

        assertEquals("Wireless Mouse", found.get(0).get("name").asText());
        assertEquals("Wireless Mouse", sorted.get(0).get("product").get("name").asText());
    }

    @Test
    void invalidCommandsReturnJsonErrors() throws Exception {
        JsonNode response = objectMapper.readTree(commandService.processMessage("SORT COLOR"));

        assertEquals("Invalid sort criteria. Use NAME or PRICE", response.get("error").asText());
    }
}
