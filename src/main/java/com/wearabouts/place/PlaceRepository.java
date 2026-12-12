package com.wearabouts.place;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

@Repository
public class PlaceRepository {

    // In memory until Postgres; shared by all request threads, hence concurrent.
    private final Map<Long, Place> places = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public Place add(String name, Category category, String city) {
        Place place = new Place(nextId.getAndIncrement(), name, category, city, PlaceStatus.WANT_TO_GO);
        places.put(place.id(), place);
        return place;
    }

    public Place save(Place place) {
        places.put(place.id(), place);
        return place;
    }

    public Optional<Place> findById(Long id) {
        return Optional.ofNullable(places.get(id));
    }

    public List<Place> findAll() {
        return List.copyOf(places.values());
    }
}
