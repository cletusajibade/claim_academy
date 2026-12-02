package com.claimacademy.shelter;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Tools are plain methods: test them directly, no model needed. */
class ShelterToolsTest {

    private final ShelterRepository repository = new ShelterRepository();
    private final ShelterTools tools = new ShelterTools(repository);
    private final ToolContext ana = new ToolContext(Map.of("visitor", "Ana"));

    @Test
    void findsAvailablePetsBySpecies() {
        assertThat(tools.findAvailablePets("dog")).extracting(Pet::name).containsExactly("Rocket", "Pepper");
        assertThat(tools.findAvailablePets(null)).hasSize(5);
    }

    @Test
    void reservesAPetForTheVisitorFromTheToolContext() {
        assertThat(tools.reservePet(4, ana)).contains("Pepper", "Ana");
        assertThat(repository.findById(4).orElseThrow().reservedBy()).isEqualTo("Ana");
        assertThat(tools.findAvailablePets("dog")).extracting(Pet::name).containsExactly("Rocket");
    }

    @Test
    void cannotReserveTwiceOrAPetThatDoesNotExist() {
        tools.reservePet(1, ana);

        assertThatThrownBy(() -> tools.reservePet(1, ana)).hasMessageContaining("already reserved");
        assertThatThrownBy(() -> tools.reservePet(99, ana)).hasMessageContaining("no pet with id 99");
    }
}
