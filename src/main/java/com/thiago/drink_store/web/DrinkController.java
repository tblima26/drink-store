package com.thiago.drink_store.web;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.thiago.drink_store.application.DrinkService;
import com.thiago.drink_store.web.dto.DrinkRequest;
import com.thiago.drink_store.web.dto.DrinkResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/drinks")
public class DrinkController {

    private final DrinkService drinkService;

    public DrinkController(DrinkService drinkService) {
        this.drinkService = drinkService;
    }

    @GetMapping
    public List<DrinkResponse> list() {
        return drinkService.listAll().stream().map(DrinkResponse::from).toList();
    }

    @GetMapping("/{id}")
    public DrinkResponse get(@PathVariable String id) {
        return DrinkResponse.from(drinkService.getById(id));
    }

    @PostMapping
    public ResponseEntity<DrinkResponse> create(@Valid @RequestBody DrinkRequest request) {
        DrinkResponse created = DrinkResponse.from(drinkService.create(
                request.name(), request.description(), request.price(), request.stock()));
        return ResponseEntity.created(URI.create("/api/drinks/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public DrinkResponse update(@PathVariable String id, @Valid @RequestBody DrinkRequest request) {
        return DrinkResponse.from(drinkService.update(
                id, request.name(), request.description(), request.price(), request.stock()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        drinkService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
