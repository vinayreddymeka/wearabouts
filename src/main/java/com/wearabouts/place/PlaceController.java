package com.wearabouts.place;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/places")
public class PlaceController {

    private final PlaceService service;

    public PlaceController(PlaceService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Place> create(@Valid @RequestBody CreatePlaceRequest request) {
        Place saved = service.create(request);
        return ResponseEntity.created(URI.create("/places/" + saved.id())).body(saved);
    }

    @GetMapping("/{id}")
    public Place get(@PathVariable Long id) {
        return service.get(id);
    }

    @PatchMapping("/{id}/status")
    public Place changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeStatusRequest request) {
        return service.changeStatus(id, request.status());
    }

    @GetMapping
    public List<Place> list(@RequestParam(required = false) String city,
                            @RequestParam(required = false) Category category,
                            @RequestParam(required = false) PlaceStatus status) {
        return service.list(city, category, status);
    }
}
