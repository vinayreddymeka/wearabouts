package com.wearabouts.place;

public class PlaceNotFoundException extends RuntimeException {

    public PlaceNotFoundException(Long id) {
        super("No place with id " + id);
    }
}
