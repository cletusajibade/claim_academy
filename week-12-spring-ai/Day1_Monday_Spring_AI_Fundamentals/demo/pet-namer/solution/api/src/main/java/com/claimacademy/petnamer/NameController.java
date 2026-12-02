package com.claimacademy.petnamer;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** POST /api/names  →  three name ideas as JSON. The browser calls US; only we call Claude. */
@RestController
public class NameController {

    private final NameService nameService;

    public NameController(NameService nameService) {
        this.nameService = nameService;
    }

    @PostMapping("/api/names")
    public NameResponse suggest(@Valid @RequestBody NameRequest request) {
        return nameService.suggestNames(request.description());
    }
}
