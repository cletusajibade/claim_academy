package com.claimacademy.shelter;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * TOOLS: plain Java methods + @Tool. Spring AI sends each tool's NAME, DESCRIPTION and
 * PARAMETERS (as a JSON schema) to the model. The model never runs code: it ASKS us to call
 * a tool, Spring AI runs the method, and sends the result back to the model.
 *
 * Least privilege: there is a tool to RESERVE a pet, but none to delete pets or edit them.
 */
@Component
public class ShelterTools {

    private final ShelterRepository repository;

    public ShelterTools(ShelterRepository repository) {
        this.repository = repository;
    }

    // ① A READ tool. The description tells the model WHEN to use it: write it for the model.
    @Tool(description = "List the pets that are available for adoption. Use it before recommending a pet.")
    public List<Pet> findAvailablePets(
            @ToolParam(description = "Only this species, e.g. cat, dog or rabbit. Leave empty for all.",
                    required = false) String species) {
        return repository.findAll().stream()
                .filter(Pet::available)
                .filter(p -> species == null || species.isBlank() || p.species().equalsIgnoreCase(species.strip()))
                .toList();
    }

    // ② An ACTION tool. It changes data, so it checks everything itself: the model's
    //    arguments are untrusted input, exactly like a request body from a browser.
    //    ToolContext carries data from OUR code (who is logged in), never from the model.
    @Tool(description = "Reserve an available pet for the visitor you are talking to.")
    public String reservePet(@ToolParam(description = "The pet's id from findAvailablePets") int petId,
                             ToolContext toolContext) {
        String visitor = (String) toolContext.getContext().get("visitor");
        Pet pet = repository.findById(petId)
                .orElseThrow(() -> new IllegalArgumentException("There is no pet with id " + petId));
        if (!pet.available()) {
            // an exception message goes back to the MODEL, which explains it to the user
            throw new IllegalStateException(pet.name() + " is already reserved");
        }
        repository.save(pet.reserveFor(visitor));
        return pet.name() + " is reserved for " + visitor + ". Please visit within 3 days.";
    }

    // ③ returnDirect = true: the tool's result goes STRAIGHT to the user, without a second
    //    trip to the model. Faster and cheaper when the tool's text is already the answer.
    //    PlainTextResultConverter: send the text as is, not as a JSON string in quotes.
    @Tool(description = "The shelter's opening hours and address.",
            returnDirect = true, resultConverter = PlainTextResultConverter.class)
    public String openingHours() {
        return "We are open Tuesday to Saturday, 10:00 to 18:00, at 12 Paw Street.";
    }
}
