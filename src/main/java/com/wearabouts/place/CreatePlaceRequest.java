package com.wearabouts.place;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreatePlaceRequest(
        @NotBlank String name,
        @NotNull Category category,
        @NotBlank String city) {
}
