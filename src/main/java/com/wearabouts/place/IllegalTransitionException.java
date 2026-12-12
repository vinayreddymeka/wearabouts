package com.wearabouts.place;

public class IllegalTransitionException extends RuntimeException {

    public IllegalTransitionException(PlaceStatus from, PlaceStatus to) {
        super("Can't move a place from " + from + " to " + to);
    }
}
