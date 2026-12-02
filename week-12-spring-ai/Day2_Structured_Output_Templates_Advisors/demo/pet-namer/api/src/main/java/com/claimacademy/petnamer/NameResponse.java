package com.claimacademy.petnamer;

import java.util.List;

/** What we send back:  { "names": [ { "name": "Biscuit", "meaning": "..." }, ... ] } */
public record NameResponse(List<PetName> names) {

    public record PetName(String name, String meaning) {
    }
}
