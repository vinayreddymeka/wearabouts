package com.wearabouts.place;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class PlaceService {

    private final PlaceRepository repository;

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

    public Place changeStatus(Long id, PlaceStatus next) {
        Place place = get(id);
        if (!place.status().canMoveTo(next)) {
            throw new IllegalTransitionException(place.status(), next);
        }
        return repository.save(place.withStatus(next));
    }

    // A null filter matches everything.
    public List<Place> list(String city, Category category, PlaceStatus status) {
        return repository.findAll().stream()
                .filter(p -> city == null || p.city().equalsIgnoreCase(city))
                .filter(p -> category == null || p.category() == category)
                .filter(p -> status == null || p.status() == status)
                .toList();
    }
}
