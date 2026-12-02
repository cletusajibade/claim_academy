package com.claimacademy.shelter;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** MCP tools are plain methods too: test them without any client. */
class ShelterMcpToolsTest {

    private final ShelterMcpTools tools = new ShelterMcpTools(new ShelterRepository());

    @Test
    void listsAvailablePets() {
        assertThat(tools.findAvailablePets("cat")).extracting(Pet::name).containsExactly("Biscuit", "Luna");
    }

    @Test
    void unknownIdIsAClearError() {
        assertThatThrownBy(() -> tools.getPet(42)).hasMessageContaining("no pet with id 42");
    }
}
