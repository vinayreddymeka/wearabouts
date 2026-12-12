package com.wearabouts.place;

import java.util.List;

import org.springframework.stereotype.Service;

// The rules live here. The controller only handles HTTP; the repository only stores data.
@Service
public class PlaceService {

    private final PlaceRepository repository;

    // Constructor injection: Spring passes in the one PlaceRepository bean.
    public PlaceService(PlaceRepository repository) {
        this.repository = repository;
    }

    public Place create(CreatePlaceRequest request) {
        return repository.add(request.name(), request.category(), request.city());
    }

    public Place get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new PlaceNotFoundException(id));
    }

    // Each filter is optional: null means "don't filter on this".
    public List<Place> list(String city, Category category, PlaceStatus status) {
        return repository.findAll().stream()
                .filter(p -> city == null || p.city().equalsIgnoreCase(city))
                .filter(p -> category == null || p.category() == category)
                .filter(p -> status == null || p.status() == status)
                .toList();
    }
}
