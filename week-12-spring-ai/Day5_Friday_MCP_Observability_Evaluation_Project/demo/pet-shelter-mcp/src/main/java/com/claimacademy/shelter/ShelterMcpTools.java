package com.claimacademy.shelter;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * MCP: the same kind of tools as Wednesday, but for OTHER AI apps. Claude Code, Claude Desktop
 * or an IDE agent connects to http://localhost:8080/mcp, sees these tools and can call them.
 *
 * Least privilege, again: strangers' AI clients get READ-ONLY tools. reservePet is not here.
 */
@Component
public class ShelterMcpTools {

    private final ShelterRepository repository;

    public ShelterMcpTools(ShelterRepository repository) {
        this.repository = repository;
    }

    @McpTool(name = "find_available_pets",
            description = "List the pets that are available for adoption at the shelter, optionally by species.")
    public List<Pet> findAvailablePets(
            @McpToolParam(description = "cat, dog or rabbit; leave empty for all", required = false) String species) {
        return repository.findAll().stream()
                .filter(Pet::available)
                .filter(p -> species == null || species.isBlank() || p.species().equalsIgnoreCase(species.strip()))
                .toList();
    }

    @McpTool(name = "get_pet", description = "Get one pet by its id.")
    public Pet getPet(@McpToolParam(description = "The pet's id") int id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("There is no pet with id " + id));
    }

    @McpTool(name = "opening_hours", description = "The shelter's opening hours and address.")
    public String openingHours() {
        return "We are open Tuesday to Saturday, 10:00 to 18:00, at 12 Paw Street.";
    }
}
