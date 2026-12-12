package com.wearabouts.place;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// HTTP only: read the request, call the service, pick the status code.
@RestController
@RequestMapping("/places")
public class PlaceController {

    private final PlaceService service;

    public PlaceController(PlaceService service) {
        this.service = service;
    }

    // POST /places -> 201 Created, a Location header, and the new place as JSON.
    @PostMapping
    public ResponseEntity<Place> create(@RequestBody CreatePlaceRequest request) {
        Place saved = service.create(request);
        return ResponseEntity.created(URI.create("/places/" + saved.id())).body(saved);
    }

    // GET /places/1 -> 200 and the place, or 404 if there's no place 1.
    @GetMapping("/{id}")
    public Place get(@PathVariable Long id) {
        return service.get(id);
    }

    // GET /places?city=Tampa&category=CAFE&status=WANT_TO_GO -> 200 and a list. Every filter is optional.
    @GetMapping
    public List<Place> list(@RequestParam(required = false) String city,
                            @RequestParam(required = false) Category category,
                            @RequestParam(required = false) PlaceStatus status) {
        return service.list(city, category, status);
    }
}
