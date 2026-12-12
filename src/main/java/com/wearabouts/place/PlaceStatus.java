package com.wearabouts.place;

public enum PlaceStatus {
    WANT_TO_GO, VISITED, ARCHIVED;

    // No default case, so a new status won't compile until its moves are decided.
    boolean canMoveTo(PlaceStatus next) {
        return switch (this) {
            case WANT_TO_GO -> next == VISITED || next == ARCHIVED;
            case VISITED -> next == ARCHIVED;
            case ARCHIVED -> false;
        };
    }
}
