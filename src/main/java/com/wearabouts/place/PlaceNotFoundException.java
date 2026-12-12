package com.wearabouts.place;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Thrown when no place has the given id. @ResponseStatus makes Spring answer 404.
// On Day 5 a @RestControllerAdvice turns it into a ProblemDetail body.
@ResponseStatus(HttpStatus.NOT_FOUND)
public class PlaceNotFoundException extends RuntimeException {

    public PlaceNotFoundException(Long id) {
        super("No place with id " + id);
    }
}
