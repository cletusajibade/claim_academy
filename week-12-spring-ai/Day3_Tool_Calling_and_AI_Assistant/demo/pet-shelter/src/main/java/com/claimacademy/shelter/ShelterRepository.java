package com.claimacademy.shelter;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** An in-memory "database" so the demo needs no setup. Same idea as a JPA repository. */
@Repository
public class ShelterRepository {

    private final Map<Integer, Pet> pets = new TreeMap<>();

    public ShelterRepository() {
        save(new Pet(1, "Biscuit", "cat", 3, "lazy, loves cardboard boxes", null));
        save(new Pet(2, "Rocket", "dog", 1, "energetic, needs long walks", null));
        save(new Pet(3, "Mochi", "rabbit", 2, "shy, likes quiet rooms", null));
        save(new Pet(4, "Pepper", "dog", 7, "calm, great with kids", null));
        save(new Pet(5, "Luna", "cat", 5, "curious, talks a lot", null));
    }

    public synchronized List<Pet> findAll() {
        return List.copyOf(pets.values());
    }

    public synchronized Optional<Pet> findById(int id) {
        return Optional.ofNullable(pets.get(id));
    }

    public synchronized Pet save(Pet pet) {
        pets.put(pet.id(), pet);
        return pet;
    }
}
