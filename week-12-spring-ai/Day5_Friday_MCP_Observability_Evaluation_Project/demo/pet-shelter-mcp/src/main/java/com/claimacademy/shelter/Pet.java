package com.claimacademy.shelter;

/** One animal at the shelter. reservedBy is null while the pet is still available. */
public record Pet(int id, String name, String species, int ageYears, String personality, String reservedBy) {

    public boolean available() {
        return reservedBy == null;
    }

    public Pet reserveFor(String visitor) {
        return new Pet(id, name, species, ageYears, personality, visitor);
    }
}
