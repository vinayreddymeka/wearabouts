package com.wearabouts.place;

// A record: immutable, so it's safe when many request threads share it.
// To change the status later, we create a new Place and put it back in the repository.
public record Place(Long id, String name, Category category, String city, PlaceStatus status) {
}
