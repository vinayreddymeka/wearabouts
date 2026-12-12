package com.wearabouts.place;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PlaceStatusTest {

    @ParameterizedTest(name = "{0} -> {1} allowed: {2}")
    @CsvSource({
            "WANT_TO_GO, WANT_TO_GO, false",
            "WANT_TO_GO, VISITED,    true",
            "WANT_TO_GO, ARCHIVED,   true",
            "VISITED,    WANT_TO_GO, false",
            "VISITED,    VISITED,    false",
            "VISITED,    ARCHIVED,   true",
            "ARCHIVED,   WANT_TO_GO, false",
            "ARCHIVED,   VISITED,    false",
            "ARCHIVED,   ARCHIVED,   false"
    })
    void canMoveTo(PlaceStatus from, PlaceStatus to, boolean allowed) {
        assertThat(from.canMoveTo(to)).isEqualTo(allowed);
    }
}
