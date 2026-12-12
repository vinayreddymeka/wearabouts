package com.wearabouts.place;

public record Place(Long id, String name, Category category, String city, PlaceStatus status) {

    public Place withStatus(PlaceStatus newStatus) {
        return new Place(id, name, category, city, newStatus);
    }
}
